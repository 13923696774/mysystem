package com.gym.task;

import com.gym.entity.Transaction;
import com.gym.mapper.TransactionMapper;
import com.gym.entity.TransactionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class FinanceBackupTask {
    
    private static final Logger log = LoggerFactory.getLogger(FinanceBackupTask.class);
    
    @Autowired
    private TransactionMapper transactionMapper;
    
    // 备份文件保存路径，默认为当前目录下的backup文件夹
    @Value("${finance.backup.path:./backup}")
    private String backupPath;
    
    @Scheduled(cron = "0 0 1 * * ?")  // 每天凌晨1点执行备份
    public void dailyBackup() {
        log.info("开始每日财务数据备份...");
        
        try {
            // 创建备份目录（如果不存在）
            File backupDir = new File(backupPath);
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }
            
            // 获取昨天的日期范围
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime yesterdayStart = now.minusDays(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime yesterdayEnd = now.minusDays(1).withHour(23).withMinute(59).withSecond(59);
            
            // 创建查询条件
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Transaction> queryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            
            // 只备份成功的交易
            queryWrapper.eq("status", TransactionStatus.SUCCESS);
            
            // 添加日期范围条件
            queryWrapper.between("create_time", yesterdayStart, yesterdayEnd);
            
            // 按创建时间排序
            queryWrapper.orderByAsc("create_time");
            
            // 查询交易记录
            List<Transaction> transactions = transactionMapper.selectList(queryWrapper);
            
            if (transactions.isEmpty()) {
                log.info("昨日无交易记录，跳过备份");
                return;
            }
            
            // 生成备份文件名
            String dateStr = yesterdayStart.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String fileName = "transactions_backup_" + dateStr + ".csv";
            File backupFile = new File(backupDir, fileName);
            
            // 写入备份文件
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(backupFile), "UTF-8")) {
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
                log.info("财务数据备份完成，备份文件：{}", backupFile.getAbsolutePath());
            }
            
        } catch (IOException e) {
            log.error("财务数据备份失败：{}", e.getMessage());
        }
    }
}