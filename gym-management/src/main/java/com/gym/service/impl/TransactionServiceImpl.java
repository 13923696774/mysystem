package com.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.common.Result;
import com.gym.entity.Transaction;
import com.gym.entity.TransactionStatus;
import com.gym.entity.TransactionType;
import com.gym.entity.User;
import com.gym.exception.BusinessException;
import com.gym.mapper.TransactionMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.LogService;
import com.gym.service.TransactionService;
import com.gym.vo.DailyStatsVO;
import com.gym.vo.FinanceStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class TransactionServiceImpl extends ServiceImpl<TransactionMapper, Transaction> implements TransactionService {
    
    @Autowired
    private TransactionMapper transactionMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private LogService logService;
    
    @Override
    public Transaction createTransaction(Transaction transaction) {
        // 设置创建时间
        transaction.setCreateTime(java.time.LocalDateTime.now());
        // 保存交易记录
        save(transaction);
        return transaction;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> recharge(Long memberId, BigDecimal amount, String paymentMethod) {
        // 1. 验证金额必须大于0
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
        
        // 2. 生成唯一订单号
        String orderNo = generateOrderNo("R");
        
        // 3. 创建充值记录（状态为PENDING）
        Transaction transaction = new Transaction();
        transaction.setMemberId(memberId);
        transaction.setType(TransactionType.RECHARGE);
        transaction.setAmount(amount);
        transaction.setPaymentMethod(paymentMethod);
        transaction.setOrderNo(orderNo);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription("会员充值");
        transactionMapper.insert(transaction);
        
        try {
            // 4. 模拟支付成功（实际项目会调用第三方支付接口）
            // 这里简化处理，直接标记为成功
            
            // 5. 更新交易状态为SUCCESS
            transaction.setStatus(TransactionStatus.SUCCESS);
            transactionMapper.updateById(transaction);
            
            // 6. 更新会员余额
            User member = userMapper.selectById(memberId);
            BigDecimal newBalance = member.getBalance().add(amount);
            member.setBalance(newBalance);
            userMapper.updateById(member);
            
            // 7. 记录操作日志
            logService.logOperation(memberId, "recharge",
                                    String.format("充值%.2f元，订单号：%s", amount, orderNo));
            
            return Result.success(orderNo);
            
        } catch (Exception e) {
            // 支付失败，更新状态为FAILED
            transaction.setStatus(TransactionStatus.FAILED);
            transactionMapper.updateById(transaction);
            throw new BusinessException("充值失败：" + e.getMessage());
        }
    }
    
    @Override
    public Transaction getTransactionByOrderNo(String orderNo) {
        // 使用MyBatis-Plus的查询方法
        return transactionMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Transaction>()
                .eq(Transaction::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> processRefund(Long transactionId) {
        // 1. 获取原交易记录
        Transaction originalTransaction = transactionMapper.selectById(transactionId);
        if (originalTransaction == null) {
            throw new BusinessException("交易记录不存在");
        }
        
        // 2. 检查是否可以退款
        if (originalTransaction.getStatus() != TransactionStatus.SUCCESS) {
            throw new BusinessException("只有成功的交易才能退款");
        }
        
        // 3. 生成退款订单号
        String refundOrderNo = generateOrderNo("RF");
        
        // 4. 创建退款交易记录
        Transaction refundTransaction = new Transaction();
        refundTransaction.setMemberId(originalTransaction.getMemberId());
        refundTransaction.setType(TransactionType.REFUND);
        refundTransaction.setAmount(originalTransaction.getAmount());
        refundTransaction.setPaymentMethod(originalTransaction.getPaymentMethod());
        refundTransaction.setOrderNo(refundOrderNo);
        refundTransaction.setStatus(TransactionStatus.PENDING);
        refundTransaction.setDescription("退款：" + originalTransaction.getDescription());
        refundTransaction.setRemark("原订单号：" + originalTransaction.getOrderNo());
        transactionMapper.insert(refundTransaction);
        
        try {
            // 5. 模拟退款成功
            
            // 6. 更新退款交易状态为SUCCESS
            refundTransaction.setStatus(TransactionStatus.SUCCESS);
            transactionMapper.updateById(refundTransaction);
            
            // 7. 更新会员余额
            User member = userMapper.selectById(originalTransaction.getMemberId());
            BigDecimal newBalance = member.getBalance().subtract(originalTransaction.getAmount());
            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("会员余额不足，无法退款");
            }
            member.setBalance(newBalance);
            userMapper.updateById(member);
            
            // 8. 记录操作日志
            logService.logOperation(originalTransaction.getMemberId(), "refund",
                                    String.format("退款%.2f元，原订单号：%s，退款订单号：%s", 
                                            originalTransaction.getAmount(), originalTransaction.getOrderNo(), refundOrderNo));
            
            return Result.success(refundOrderNo);
            
        } catch (Exception e) {
            // 退款失败，更新状态为FAILED
            refundTransaction.setStatus(TransactionStatus.FAILED);
            transactionMapper.updateById(refundTransaction);
            throw new BusinessException("退款失败：" + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> recordConsume(Long memberId, BigDecimal amount, String description) {
        // 1. 验证金额必须大于0
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("消费金额必须大于0");
        }
        
        // 2. 生成唯一订单号
        String orderNo = generateOrderNo("C");
        
        // 3. 检查会员余额
        User member = userMapper.selectById(memberId);
        if (member.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("会员余额不足");
        }
        
        // 4. 创建消费记录（状态为PENDING）
        Transaction transaction = new Transaction();
        transaction.setMemberId(memberId);
        transaction.setType(TransactionType.CONSUME);
        transaction.setAmount(amount);
        transaction.setPaymentMethod("balance");
        transaction.setOrderNo(orderNo);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setDescription(description);
        transactionMapper.insert(transaction);
        
        try {
            // 5. 更新交易状态为SUCCESS
            transaction.setStatus(TransactionStatus.SUCCESS);
            transactionMapper.updateById(transaction);
            
            // 6. 更新会员余额
            BigDecimal newBalance = member.getBalance().subtract(amount);
            member.setBalance(newBalance);
            userMapper.updateById(member);
            
            // 7. 记录操作日志
            logService.logOperation(memberId, "consume",
                                    String.format("消费%.2f元，订单号：%s，描述：%s", amount, orderNo, description));
            
            return Result.success(orderNo);
            
        } catch (Exception e) {
            // 消费失败，更新状态为FAILED
            transaction.setStatus(TransactionStatus.FAILED);
            transactionMapper.updateById(transaction);
            throw new BusinessException("消费记录失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Transaction>> getMemberTransactions(Long memberId, String type, String startDate, String endDate) {
        // 创建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 添加会员ID条件
        queryWrapper.eq("member_id", memberId);
        
        // 添加交易类型条件（如果提供）
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }
        
        // 添加日期范围条件（如果提供）
        try {
            if (startDate != null && !startDate.isEmpty()) {
                java.time.LocalDateTime startTime = java.time.LocalDate.parse(startDate)
                        .atStartOfDay();
                queryWrapper.ge("create_time", startTime);
            }
            
            if (endDate != null && !endDate.isEmpty()) {
                java.time.LocalDateTime endTime = java.time.LocalDate.parse(endDate)
                        .atTime(23, 59, 59);
                queryWrapper.le("create_time", endTime);
            }
        } catch (Exception e) {
            throw new BusinessException("日期格式错误，应为yyyy-MM-dd");
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 查询结果
        List<Transaction> transactions = transactionMapper.selectList(queryWrapper);
        
        return Result.success(transactions);
    }
    
    @Override
    public Result<Map<String, Object>> getAllTransactions(String type, String startDate, String endDate, Integer page, Integer size) {
        // 创建分页查询条件
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Transaction> pagination = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 添加交易类型条件（如果提供）
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }
        
        // 添加日期范围条件（如果提供）
        try {
            if (startDate != null && !startDate.isEmpty()) {
                java.time.LocalDateTime startTime = java.time.LocalDate.parse(startDate)
                        .atStartOfDay();
                queryWrapper.ge("create_time", startTime);
            }
            
            if (endDate != null && !endDate.isEmpty()) {
                java.time.LocalDateTime endTime = java.time.LocalDate.parse(endDate)
                        .atTime(23, 59, 59);
                queryWrapper.le("create_time", endTime);
            }
        } catch (Exception e) {
            throw new BusinessException("日期格式错误，应为yyyy-MM-dd");
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 执行分页查询
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Transaction> resultPage = 
            transactionMapper.selectPage(pagination, queryWrapper);
        
        // 构建返回结果
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("transactions", resultPage.getRecords());
        result.put("total", resultPage.getTotal());
        result.put("pages", resultPage.getPages());
        result.put("current", resultPage.getCurrent());
        result.put("size", resultPage.getSize());
        
        return Result.success(result);
    }
    
    @Override
    public Result<Map<String, Object>> getFinanceStats(String startDate, String endDate) {
        // 创建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 设置状态为成功
        queryWrapper.eq("status", TransactionStatus.SUCCESS);
        
        // 添加日期范围条件（如果提供）
        try {
            if (startDate != null && !startDate.isEmpty()) {
                java.time.LocalDateTime startTime = java.time.LocalDate.parse(startDate)
                        .atStartOfDay();
                queryWrapper.ge("create_time", startTime);
            }
            
            if (endDate != null && !endDate.isEmpty()) {
                java.time.LocalDateTime endTime = java.time.LocalDate.parse(endDate)
                        .atTime(23, 59, 59);
                queryWrapper.le("create_time", endTime);
            }
        } catch (Exception e) {
            throw new BusinessException("日期格式错误，应为yyyy-MM-dd");
        }
        
        // 统计总金额
        queryWrapper.select("SUM(amount) as totalAmount", 
                            "COUNT(*) as totalCount", 
                            "type");
        queryWrapper.groupBy("type");
        
        List<java.util.Map<String, Object>> stats = transactionMapper.selectMaps(queryWrapper);
        
        // 计算总收支
        java.math.BigDecimal totalIncome = java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalExpense = java.math.BigDecimal.ZERO;
        int totalCount = 0;
        
        for (java.util.Map<String, Object> stat : stats) {
            java.math.BigDecimal amount = (java.math.BigDecimal) stat.get("totalAmount");
            int count = ((Number) stat.get("totalCount")).intValue();
            String type = (String) stat.get("type");
            
            totalCount += count;
            
            if ("RECHARGE".equals(type)) {
                totalIncome = totalIncome.add(amount);
            } else if ("CONSUME".equals(type) || "REFUND".equals(type)) {
                totalExpense = totalExpense.add(amount);
            }
        }
        
        // 构建结果
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("totalExpense", totalExpense);
        result.put("totalCount", totalCount);
        result.put("detail", stats);
        
        return Result.success(result);
    }
    
    @Override
    public Result<Map<String, Object>> getDailyStats(String date) {
        // 如果没有提供日期，使用今天
        java.time.LocalDate targetDate = java.time.LocalDate.now();
        if (date != null && !date.isEmpty()) {
            try {
                targetDate = java.time.LocalDate.parse(date);
            } catch (Exception e) {
                throw new BusinessException("日期格式错误，应为yyyy-MM-dd");
            }
        }
        
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 设置日期范围
        java.time.LocalDateTime startTime = targetDate.atStartOfDay();
        java.time.LocalDateTime endTime = targetDate.atTime(23, 59, 59);
        
        queryWrapper.between("create_time", startTime, endTime);
        queryWrapper.eq("status", TransactionStatus.SUCCESS);
        
        // 分组统计
        queryWrapper.select("SUM(amount) as totalAmount", 
                            "COUNT(*) as totalCount", 
                            "type");
        queryWrapper.groupBy("type");
        
        List<java.util.Map<String, Object>> stats = transactionMapper.selectMaps(queryWrapper);
        
        // 计算总金额
        java.math.BigDecimal totalAmount = java.math.BigDecimal.ZERO;
        int totalCount = 0;
        
        for (java.util.Map<String, Object> stat : stats) {
            java.math.BigDecimal amount = (java.math.BigDecimal) stat.get("totalAmount");
            int count = ((Number) stat.get("totalCount")).intValue();
            
            totalAmount = totalAmount.add(amount);
            totalCount += count;
        }
        
        // 构建结果
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("date", targetDate.toString());
        result.put("totalAmount", totalAmount);
        result.put("totalCount", totalCount);
        result.put("detail", stats);
        
        return Result.success(result);
    }
    
    /**
     * 生成订单号
     * @param prefix 前缀
     * @return 订单号
     */
    private String generateOrderNo(String prefix) {
        // 格式：前缀 + 时间戳 + 随机数，如：R20240315123456001
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStr = sdf.format(new Date());
        int random = (int) ((Math.random() * 9 + 1) * 100); // 100-999
        return prefix + timeStr + random;
    }
    
    /**
     * 解析日期字符串，如果解析失败则使用默认日期
     * @param dateStr 日期字符串
     * @param defaultDate 默认日期
     * @return 解析后的日期
     */
    private Date parseDate(String dateStr, Date defaultDate) {
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                return sdf.parse(dateStr);
            } catch (ParseException e) {
                return defaultDate;
            }
        }
        return defaultDate;
    }
    
    @Override
    public FinanceStatsVO getFinanceStatsVO(String startDateStr, String endDateStr) {
        // 1. 解析日期范围，默认最近30天
        Date defaultStartDate = new Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30));
        Date startDate = parseDate(startDateStr, defaultStartDate);
        Date endDate = parseDate(endDateStr, new Date());
        
        // 2. 统计充值总额
        BigDecimal rechargeTotal = transactionMapper.sumAmountByTypeAndDate(
            "RECHARGE", startDate, endDate);
        
        // 3. 统计消费总额
        BigDecimal consumeTotal = transactionMapper.sumAmountByTypeAndDate(
            "CONSUME", startDate, endDate);
        
        // 4. 统计退款总额
        BigDecimal refundTotal = transactionMapper.sumAmountByTypeAndDate(
            "REFUND", startDate, endDate);
        
        // 5. 计算净收入
        BigDecimal netIncome = rechargeTotal.subtract(refundTotal);
        
        // 6. 统计交易笔数
        Integer rechargeCount = transactionMapper.countByTypeAndDate(
            "RECHARGE", startDate, endDate);
        Integer consumeCount = transactionMapper.countByTypeAndDate(
            "CONSUME", startDate, endDate);
        
        // 7. 封装返回结果
        FinanceStatsVO stats = new FinanceStatsVO();
        stats.setRechargeTotal(rechargeTotal != null ? rechargeTotal : BigDecimal.ZERO);
        stats.setConsumeTotal(consumeTotal != null ? consumeTotal : BigDecimal.ZERO);
        stats.setRefundTotal(refundTotal != null ? refundTotal : BigDecimal.ZERO);
        stats.setNetIncome(netIncome);
        stats.setRechargeCount(rechargeCount != null ? rechargeCount : 0);
        stats.setConsumeCount(consumeCount != null ? consumeCount : 0);
        stats.setStartDate(startDate);
        stats.setEndDate(endDate);
        
        return stats;
    }
    
    @Override
    public List<DailyStatsVO> getDailyStatsVO(String dateStr) {
        // 解析日期，默认今天
        Date queryDate = parseDate(dateStr, new Date());
        
        // 查询当天的所有交易，按小时分组统计
        List<DailyStatsVO> hourlyStats = transactionMapper.selectHourlyStats(queryDate);
        
        return hourlyStats;
    }
    
    @Override
    public BigDecimal sumMemberAmount(Long memberId, String type, java.util.Date startDate, java.util.Date endDate) {
        // 创建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 添加会员ID和交易类型条件
        queryWrapper.eq("member_id", memberId);
        queryWrapper.eq("type", type);
        
        // 只统计成功的交易
        queryWrapper.eq("status", TransactionStatus.SUCCESS);
        
        // 添加日期范围条件（如果提供）
        if (startDate != null) {
            queryWrapper.ge("create_time", startDate);
        }
        
        if (endDate != null) {
            queryWrapper.le("create_time", endDate);
        }
        
        // 统计总金额
        queryWrapper.select("IFNULL(SUM(amount), 0) as totalAmount");
        
        // 执行查询
        java.util.Map<String, Object> result = transactionMapper.selectMaps(queryWrapper).stream().findFirst().orElse(null);
        
        // 处理结果
        if (result != null && result.get("totalAmount") != null) {
            return (BigDecimal) result.get("totalAmount");
        }
        
        return BigDecimal.ZERO;
    }
}