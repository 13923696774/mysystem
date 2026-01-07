package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.entity.CardType;
import com.gym.entity.MemberCard;
import com.gym.entity.Transactions;
import com.gym.entity.User;
import com.gym.mapper.CardTypeMapper;
import com.gym.mapper.MemberCardMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.MemberCardService;
import com.gym.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class MemberCardServiceImpl implements MemberCardService {
    
    private static final Logger logger = LoggerFactory.getLogger(MemberCardServiceImpl.class);
    
    @Autowired
    private MemberCardMapper memberCardMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CardTypeMapper cardTypeMapper;
    
    @Autowired
    private TransactionService transactionService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberCard buyCard(Long memberId, Long cardTypeId) {
        logger.info("会员购买卡，会员ID: {}, 卡类型ID: {}", memberId, cardTypeId);
        
        // 1. 获取会员信息
        User user = userMapper.selectById(memberId);
        Assert.notNull(user, "会员不存在");
        
        // 2. 获取卡类型信息
        CardType cardType = cardTypeMapper.selectById(cardTypeId);
        Assert.notNull(cardType, "卡类型不存在");
        
        // 3. 验证会员余额是否足够
        Assert.isTrue(user.getBalance().compareTo(cardType.getPrice()) >= 0, "余额不足");
        
        // 4. 创建会员卡记录
        MemberCard memberCard = new MemberCard();
        memberCard.setMemberId(memberId);
        memberCard.setCardTypeId(cardTypeId);
        memberCard.setCardNo(generateCardNo());
        memberCard.setStartDate(LocalDate.now());
        
        // 计算结束日期：start_date + valid_days
        if (cardType.getValidDays() != null) {
            memberCard.setEndDate(LocalDate.now().plusDays(cardType.getValidDays()));
        }
        
        // 次卡：remaining_times = total_times
        if (cardType.getTotalTimes() != null) {
            memberCard.setRemainingTimes(cardType.getTotalTimes());
        }
        
        memberCard.setStatus("active");
        memberCard.setCreateTime(LocalDateTime.now());
        
        memberCardMapper.insert(memberCard);
        
        // 5. 扣除会员余额
        BigDecimal newBalance = user.getBalance().subtract(cardType.getPrice());
        user.setBalance(newBalance);
        userMapper.updateById(user);
        
        // 6. 记录交易流水
        Transactions transaction = new Transactions();
        transaction.setMemberId(memberId);
        transaction.setType("CONSUME");
        transaction.setAmount(cardType.getPrice());
        transaction.setPaymentMethod("balance");
        transaction.setDescription("购买[" + cardType.getName() + "]");
        transaction.setStatus("SUCCESS");
        
        transactionService.createTransaction(transaction);
        
        logger.info("会员购买卡成功，会员ID: {}, 卡ID: {}", memberId, memberCard.getId());
        return memberCard;
    }
    
    @Override
    public List<MemberCard> getMemberCards(Long memberId) {
        logger.info("获取会员的所有卡，会员ID: {}", memberId);
        
        LambdaQueryWrapper<MemberCard> queryWrapper = Wrappers.lambdaQuery(MemberCard.class);
        queryWrapper.eq(MemberCard::getMemberId, memberId);
        queryWrapper.orderByDesc(MemberCard::getCreateTime);
        
        List<MemberCard> memberCards = memberCardMapper.selectList(queryWrapper);
        logger.info("获取会员的所有卡成功，会员ID: {}, 卡数量: {}", memberId, memberCards.size());
        return memberCards;
    }
    
    @Override
    public MemberCard getCardDetail(Long cardId) {
        logger.info("获取卡详情，卡ID: {}", cardId);
        
        MemberCard memberCard = memberCardMapper.selectById(cardId);
        Assert.notNull(memberCard, "卡不存在");
        
        logger.info("获取卡详情成功，卡ID: {}", cardId);
        return memberCard;
    }
    
    @Override
    public boolean checkCardValid(Long cardId) {
        logger.info("检查卡是否有效，卡ID: {}", cardId);
        
        MemberCard memberCard = memberCardMapper.selectById(cardId);
        if (memberCard == null) {
            logger.info("卡不存在，卡ID: {}", cardId);
            return false;
        }
        
        // 检查状态是否为active
        if (!"active".equals(memberCard.getStatus())) {
            logger.info("卡状态不是active，卡ID: {}", cardId);
            return false;
        }
        
        // 检查结束日期
        if (memberCard.getEndDate() != null && LocalDate.now().isAfter(memberCard.getEndDate())) {
            logger.info("卡已过期，卡ID: {}", cardId);
            return false;
        }
        
        // 检查剩余次数（如果是次卡）
        if (memberCard.getRemainingTimes() != null && memberCard.getRemainingTimes() <= 0) {
            logger.info("卡剩余次数不足，卡ID: {}", cardId);
            return false;
        }
        
        logger.info("卡有效，卡ID: {}", cardId);
        return true;
    }
    
    @Override
    public Page<MemberCard> getAllMemberCards(int page, int size) {
        logger.info("获取所有会员卡，页码: {}, 每页大小: {}", page, size);
        
        Page<MemberCard> memberCardPage = new Page<>(page, size);
        Page<MemberCard> result = memberCardMapper.selectPage(memberCardPage, null);
        
        logger.info("获取所有会员卡成功，总记录数: {}", result.getTotal());
        return result;
    }
    
    /**
     * 生成卡号
     * @return 卡号
     */
    private String generateCardNo() {
        StringBuilder sb = new StringBuilder();
        sb.append("GYM");
        sb.append(LocalDate.now().toString().replace("-", ""));
        sb.append(String.format("%06d", new Random().nextInt(1000000)));
        return sb.toString();
    }
}
