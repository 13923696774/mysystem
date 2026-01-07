package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gym.dto.CardTypeDTO;
import com.gym.entity.CardType;
import com.gym.entity.MemberCard;
import com.gym.mapper.CardTypeMapper;
import com.gym.mapper.MemberCardMapper;
import com.gym.service.CardTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

@Service
public class CardTypeServiceImpl implements CardTypeService {
    
    private static final Logger logger = LoggerFactory.getLogger(CardTypeServiceImpl.class);
    
    @Autowired
    private CardTypeMapper cardTypeMapper;
    
    @Autowired
    private MemberCardMapper memberCardMapper;

    @Override
    public List<CardType> listAll() {
        logger.info("获取所有卡类型");
        return cardTypeMapper.selectList(null);
    }

    @Override
    public CardType add(CardTypeDTO cardTypeDTO) {
        logger.info("添加卡类型: {}", cardTypeDTO);
        CardType cardType = new CardType();
        
        // 设置基本信息
        cardType.setPrice(cardTypeDTO.getPrice());
        cardType.setDescription(cardTypeDTO.getDescription());
        cardType.setStatus("active");
        
        // 根据卡类型设置名称、有效期和次数
        switch (cardTypeDTO.getCardType()) {
            case "day":
                cardType.setName("日卡");
                cardType.setValidDays(1);
                cardType.setTotalTimes(null);
                break;
            case "month":
                cardType.setName("月卡");
                cardType.setValidDays(30);
                cardType.setTotalTimes(null);
                break;
            case "year":
                cardType.setName("年卡");
                cardType.setValidDays(365);
                cardType.setTotalTimes(null);
                break;
            case "time":
                cardType.setName("次卡");
                cardType.setValidDays(null);
                cardType.setTotalTimes(10);
                break;
        }
        
        cardTypeMapper.insert(cardType);
        logger.info("卡类型添加成功: {}", cardType);
        return cardType;
    }

    @Override
    public CardType update(Long id, CardTypeDTO cardTypeDTO) {
        logger.info("更新卡类型，ID: {}, 数据: {}", id, cardTypeDTO);
        
        // 检查卡类型是否存在
        CardType existingCardType = cardTypeMapper.selectById(id);
        Assert.notNull(existingCardType, "卡类型不存在");
        
        // 更新基本信息
        existingCardType.setPrice(cardTypeDTO.getPrice());
        existingCardType.setDescription(cardTypeDTO.getDescription());
        
        // 根据卡类型更新名称、有效期和次数
        switch (cardTypeDTO.getCardType()) {
            case "day":
                existingCardType.setName("日卡");
                existingCardType.setValidDays(1);
                existingCardType.setTotalTimes(null);
                break;
            case "month":
                existingCardType.setName("月卡");
                existingCardType.setValidDays(30);
                existingCardType.setTotalTimes(null);
                break;
            case "year":
                existingCardType.setName("年卡");
                existingCardType.setValidDays(365);
                existingCardType.setTotalTimes(null);
                break;
            case "time":
                existingCardType.setName("次卡");
                existingCardType.setValidDays(null);
                existingCardType.setTotalTimes(10);
                break;
        }
        
        cardTypeMapper.updateById(existingCardType);
        logger.info("卡类型更新成功: {}", existingCardType);
        return existingCardType;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("删除卡类型，ID: {}", id);
        
        // 检查是否有会员正在使用该卡类型
        LambdaQueryWrapper<MemberCard> queryWrapper = Wrappers.lambdaQuery(MemberCard.class);
        queryWrapper.eq(MemberCard::getCardTypeId, id);
        queryWrapper.eq(MemberCard::getStatus, "active");
        long count = memberCardMapper.selectCount(queryWrapper);
        
        Assert.isTrue(count == 0, "该卡类型正在被会员使用，无法删除");
        
        // 删除卡类型
        int result = cardTypeMapper.deleteById(id);
        logger.info("卡类型删除成功，ID: {}", id);
        return result > 0;
    }
}