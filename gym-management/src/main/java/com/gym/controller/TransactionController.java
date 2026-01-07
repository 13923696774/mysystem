package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gym.common.Result;
import com.gym.entity.Transactions;
import com.gym.entity.User;
import com.gym.mapper.TransactionsMapper;
import com.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/member/transactions")
public class TransactionController {

    @Autowired
    private TransactionsMapper transactionsMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取当前登录用户的ID
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        
        // 从数据库获取用户ID
        User user = userMapper.selectByUsername(username);
        return user.getId();
    }

    /**
     * 会员查看自己的交易记录
     * @return 交易记录列表
     */
    @GetMapping
    public Result<List<Transactions>> getMemberTransactions() {
        // 获取当前登录会员ID
        Long memberId = getCurrentUserId();

        // 查询会员的交易记录，按创建时间降序排序
        LambdaQueryWrapper<Transactions> queryWrapper = Wrappers.lambdaQuery(Transactions.class);
        queryWrapper.eq(Transactions::getMemberId, memberId)
                .orderByDesc(Transactions::getCreateTime);

        List<Transactions> transactions = transactionsMapper.selectList(queryWrapper);

        return Result.success(transactions);
    }
}