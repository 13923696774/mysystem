package com.gym.task;

import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class FinanceReconciliationTask {
    
    private static final Logger log = LoggerFactory.getLogger(FinanceReconciliationTask.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private TransactionService transactionService;
    
    @Scheduled(cron = "0 0 2 * * ?")  // 每天凌晨2点执行
    public void dailyReconciliation() {
        log.info("开始每日财务对账...");
        
        // 1. 获取所有会员
        List<User> members = userMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getRole, "member"));
        
        for (User member : members) {
            // 2. 计算理论余额：初始余额 + 充值总额 - 消费总额
            BigDecimal rechargeTotal = transactionService.sumMemberAmount(
                member.getId(), "RECHARGE", null, null);
            BigDecimal consumeTotal = transactionService.sumMemberAmount(
                member.getId(), "CONSUME", null, null);
            
            // 会员的初始余额默认为0，所以理论余额 = 充值总额 - 消费总额
            BigDecimal theoreticalBalance = rechargeTotal.subtract(consumeTotal);
            
            // 3. 与实际余额比较
            if (theoreticalBalance.compareTo(member.getBalance()) != 0) {
                log.warn("会员{}余额不一致，理论值：{}，实际值：{}",
                        member.getId(), theoreticalBalance, member.getBalance());
                
                // 4. 可选的自动修复（当前注释掉，如需自动修复可取消注释）
                // member.setBalance(theoreticalBalance);
                // userMapper.updateById(member);
            }
        }
        
        log.info("每日财务对账完成");
    }
}