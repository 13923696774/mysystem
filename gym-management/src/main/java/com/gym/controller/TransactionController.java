package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.RechargeDTO;
import com.gym.entity.Transaction;
import com.gym.entity.User;
import com.gym.mapper.TransactionMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "财务管理")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionMapper transactionMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取当前登录用户的ID
     * @return 用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        User user = userMapper.selectByUsername(username);
        return user != null ? user.getId() : null;
    }

    /**
     * 检查用户是否有指定角色
     * @param authentication 认证信息
     * @param role 角色名称
     * @return 是否有该角色
     */
    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    @PostMapping("/recharge")
    @PreAuthorize("hasAnyRole('MEMBER', 'STAFF', 'ADMIN')")
    @Operation(summary = "会员充值")
    public Result<String> recharge(@RequestBody RechargeDTO dto, Authentication authentication) {
        Long memberId = dto.getMemberId() != null ? dto.getMemberId() : 
                        getCurrentUserId(authentication);
        
        // 如果是员工或管理员为他人充值，需要验证权限
        if (dto.getMemberId() != null && 
            !hasRole(authentication, "ADMIN") && 
            !hasRole(authentication, "STAFF")) {
            throw new AccessDeniedException("无权为他人充值");
        }
        
        return transactionService.recharge(memberId, dto.getAmount(), 
                                           dto.getPaymentMethod());
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('MEMBER')")
    @Operation(summary = "获取我的交易记录")
    public Result<List<Transaction>> getMyTransactions(Authentication authentication, 
                                    @RequestParam(required = false) String type, 
                                    @RequestParam(required = false) String startDate, 
                                    @RequestParam(required = false) String endDate) {
        Long memberId = getCurrentUserId(authentication);
        return transactionService.getMemberTransactions(memberId, type, 
                                                       startDate, endDate);
    }
    
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @Operation(summary = "获取所有交易记录（员工/管理员）")
    public Result<Map<String, Object>> getAllTransactions(@RequestParam(required = false) String type, 
                                     @RequestParam(required = false) String startDate, 
                                     @RequestParam(required = false) String endDate, 
                                     @RequestParam(defaultValue = "1") Integer page, 
                                     @RequestParam(defaultValue = "20") Integer size) {
        return transactionService.getAllTransactions(type, startDate, 
                                                    endDate, page, size);
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "获取财务统计")
    public Result<Map<String, Object>> getFinanceStats(@RequestParam(required = false) String startDate, 
                                  @RequestParam(required = false) String endDate) {
        return transactionService.getFinanceStats(startDate, endDate);
    }
    
    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "获取每日流水统计")
    public Result<Map<String, Object>> getDailyStats(@RequestParam(required = false) String date) {
        return transactionService.getDailyStats(date);
    }
    
    @PostMapping("/repair/balance")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "修复会员余额（管理员）")
    public Result<String> repairMemberBalances() {
        // 获取所有会员
        java.util.List<User> members = userMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, "member"));
        
        int repairedCount = 0;
        for (User member : members) {
            // 重新计算理论余额
            java.math.BigDecimal rechargeTotal = transactionService.sumMemberAmount(
                member.getId(), "RECHARGE", null, null);
            java.math.BigDecimal consumeTotal = transactionService.sumMemberAmount(
                member.getId(), "CONSUME", null, null);
            
            java.math.BigDecimal theoreticalBalance = rechargeTotal.subtract(consumeTotal);
            
            // 如果余额不一致，则修复
            if (theoreticalBalance.compareTo(member.getBalance()) != 0) {
                member.setBalance(theoreticalBalance);
                userMapper.updateById(member);
                repairedCount++;
            }
        }
        
        return Result.success("修复完成，共修复" + repairedCount + "个会员的余额");
    }
    
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "导出交易记录（员工/管理员）")
    public ResponseEntity<byte[]> exportTransactions(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String type) {
        
        // 创建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 添加日期范围条件（如果提供）
        if (StringUtils.hasText(startDate)) {
            try {
                LocalDateTime startTime = java.time.LocalDate.parse(startDate)
                        .atStartOfDay();
                queryWrapper.ge("create_time", startTime);
            } catch (Exception e) {
                throw new com.gym.exception.BusinessException("日期格式错误，应为yyyy-MM-dd");
            }
        }
        
        if (StringUtils.hasText(endDate)) {
            try {
                LocalDateTime endTime = java.time.LocalDate.parse(endDate)
                        .atTime(23, 59, 59);
                queryWrapper.le("create_time", endTime);
            } catch (Exception e) {
                throw new com.gym.exception.BusinessException("日期格式错误，应为yyyy-MM-dd");
            }
        }
        
        // 添加交易类型条件（如果提供）
        if (StringUtils.hasText(type)) {
            queryWrapper.eq("type", type);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 查询交易记录
        List<Transaction> transactions = transactionMapper.selectList(queryWrapper);
        
        try {
            // 生成CSV内容
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Writer writer = new OutputStreamWriter(outputStream, "UTF-8");
            
            // 写入CSV表头
            writer.write("交易ID,会员ID,交易类型,金额,支付方式,状态,订单号,描述,备注,创建时间,更新时间\n");
            
            // 写入CSV数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (Transaction transaction : transactions) {
                writer.write(transaction.getId() + ",");
                writer.write(transaction.getMemberId() + ",");
                writer.write(transaction.getType() + ",");
                writer.write(transaction.getAmount() + ",");
                writer.write(transaction.getPaymentMethod() + ",");
                writer.write(transaction.getStatus() + ",");
                writer.write(transaction.getOrderNo() + ",");
                writer.write(transaction.getDescription() != null ? 
                             transaction.getDescription().replace(",", "") + "," : ",");
                writer.write(transaction.getRemark() != null ? 
                             transaction.getRemark().replace(",", "") + "," : ",");
                writer.write(transaction.getCreateTime() != null ? 
                             transaction.getCreateTime().format(formatter) + "," : ",");
                writer.write(transaction.getUpdateTime() != null ? 
                             transaction.getUpdateTime().format(formatter) : "");
                writer.write("\n");
            }
            
            writer.flush();
            writer.close();
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            String fileName = "transactions_" + java.time.LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
            headers.setContentDispositionFormData("attachment", fileName);
            
            return new ResponseEntity<>(outputStream.toByteArray(), headers, HttpStatus.OK);
            
        } catch (IOException e) {
            throw new com.gym.exception.BusinessException("导出失败：" + e.getMessage());
        }
    }
}