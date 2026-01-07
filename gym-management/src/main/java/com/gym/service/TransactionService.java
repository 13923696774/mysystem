package com.gym.service;

import com.gym.entity.Transactions;

public interface TransactionService {
    /**
     * 创建交易记录
     * @param transaction 交易记录信息
     * @return 创建成功的交易记录
     */
    Transactions createTransaction(Transactions transaction);
}