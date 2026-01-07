package com.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gym.entity.Transactions;
import com.gym.mapper.TransactionsMapper;
import com.gym.service.TransactionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TransactionServiceImpl extends ServiceImpl<TransactionsMapper, Transactions> implements TransactionService {
    @Override
    public Transactions createTransaction(Transactions transaction) {
        // 设置创建时间
        transaction.setCreateTime(LocalDateTime.now());
        // 保存交易记录
        save(transaction);
        return transaction;
    }
}