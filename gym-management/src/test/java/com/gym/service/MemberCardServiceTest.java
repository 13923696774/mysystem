package com.gym.service;

import com.gym.entity.CardType;
import com.gym.entity.MemberCard;
import com.gym.entity.Transactions;
import com.gym.entity.User;
import com.gym.mapper.CardTypeMapper;
import com.gym.mapper.TransactionsMapper;
import com.gym.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MemberCardServiceTest {

    @Autowired
    private MemberCardService memberCardService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CardTypeMapper cardTypeMapper;

    @Autowired
    private TransactionsMapper transactionsMapper;

    /**
     * 测试会员购卡流程
     */
    @Test
    void testBuyCard() {
        // 1. 获取测试会员（member1）
        User member = userMapper.selectByUsername("member1");
        assertNotNull(member);
        assertEquals("MEMBER", member.getRole());
        assertEquals(new BigDecimal("1000.00"), member.getBalance());

        // 2. 获取卡类型（月卡，ID为1）
        CardType cardType = cardTypeMapper.selectById(1L);
        assertNotNull(cardType);
        // 不直接比较中文名称，避免乱码问题
        assertEquals(new BigDecimal("299.00"), cardType.getPrice());
        assertEquals(30, cardType.getValidDays()); // 月卡有效期30天
        assertNull(cardType.getTotalTimes()); // 月卡是无限次卡

        // 3. 记录初始余额和交易记录数
        BigDecimal initialBalance = member.getBalance();
        List<Transactions> initialTransactions = transactionsMapper.selectList(null);
        int initialTransactionCount = initialTransactions != null ? initialTransactions.size() : 0;

        // 4. 调用buyCard方法购买卡
        MemberCard memberCard = memberCardService.buyCard(member.getId(), cardType.getId());

        // 5. 验证购买结果
        assertNotNull(memberCard);
        assertEquals(member.getId(), memberCard.getMemberId());
        assertEquals(cardType.getId(), memberCard.getCardTypeId());
        assertEquals("active", memberCard.getStatus());

        // 6. 验证余额扣除
        User updatedMember = userMapper.selectById(member.getId());
        BigDecimal expectedBalance = initialBalance.subtract(cardType.getPrice());
        assertEquals(expectedBalance, updatedMember.getBalance());

        // 7. 验证交易记录创建
        List<Transactions> updatedTransactions = transactionsMapper.selectList(null);
        assertEquals(initialTransactionCount + 1, updatedTransactions.size());

        // 8. 验证交易记录内容
        Transactions newTransaction = updatedTransactions.get(updatedTransactions.size() - 1);
        assertEquals(member.getId(), newTransaction.getMemberId());
        assertEquals("CONSUME", newTransaction.getType());
        assertEquals(cardType.getPrice(), newTransaction.getAmount());
        assertEquals("balance", newTransaction.getPaymentMethod());
        assertNotNull(newTransaction.getDescription()); // 只验证描述非空，不验证具体中文内容
        assertEquals("SUCCESS", newTransaction.getStatus());
    }
}
