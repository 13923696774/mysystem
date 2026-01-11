package com.gym.service;

import com.gym.common.Result;
import com.gym.entity.Transaction;
import com.gym.vo.DailyStatsVO;
import com.gym.vo.FinanceStatsVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TransactionService {
    /**
     * 创建交易记录
     * @param transaction 交易记录信息
     * @return 创建成功的交易记录
     */
    Transaction createTransaction(Transaction transaction);
    
    /**
     * 会员充值
     * @param memberId 会员ID
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @return 充值结果
     */
    Result<String> recharge(Long memberId, BigDecimal amount, String paymentMethod);
    
    /**
     * 根据订单号获取交易记录
     * @param orderNo 订单号
     * @return 交易记录
     */
    Transaction getTransactionByOrderNo(String orderNo);
    
    /**
     * 处理退款
     * @param transactionId 交易ID
     * @return 退款结果
     */
    Result<String> processRefund(Long transactionId);
    
    /**
     * 记录消费
     * @param memberId 会员ID
     * @param amount 消费金额
     * @param description 消费描述
     * @return 消费结果
     */
    Result<String> recordConsume(Long memberId, BigDecimal amount, String description);
    
    /**
     * 获取会员交易记录
     * @param memberId 会员ID
     * @param type 交易类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易记录列表
     */
    Result<List<Transaction>> getMemberTransactions(Long memberId, String type, String startDate, String endDate);
    
    /**
     * 获取所有交易记录（员工/管理员）
     * @param type 交易类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param page 页码
     * @param size 每页大小
     * @return 分页交易记录
     */
    Result<Map<String, Object>> getAllTransactions(String type, String startDate, String endDate, Integer page, Integer size);
    
    /**
     * 获取财务统计
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 财务统计数据
     */
    Result<Map<String, Object>> getFinanceStats(String startDate, String endDate);
    
    /**
     * 获取每日统计
     * @param date 日期
     * @return 每日统计数据
     */
    Result<Map<String, Object>> getDailyStats(String date);
    

    
    /**
     * 获取财务统计数据
     * @param startDateStr 开始日期字符串
     * @param endDateStr 结束日期字符串
     * @return 财务统计数据
     */
    FinanceStatsVO getFinanceStatsVO(String startDateStr, String endDateStr);
    
    /**
     * 获取每日小时统计数据
     * @param dateStr 日期字符串
     * @return 每日小时统计数据列表
     */
    List<DailyStatsVO> getDailyStatsVO(String dateStr);
    
    /**
     * 统计特定会员在特定类型下的交易总金额
     * @param memberId 会员ID
     * @param type 交易类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易总金额
     */
    BigDecimal sumMemberAmount(Long memberId, String type, java.util.Date startDate, java.util.Date endDate);
}