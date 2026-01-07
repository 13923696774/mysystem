package com.gym.service;

import com.gym.entity.CardType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CardTypeServiceTest {

    @Autowired
    private CardTypeService cardTypeService;

    /**
     * 测试卡类型列表查询
     */
    @Test
    void testListAll() {
        List<CardType> cardTypes = cardTypeService.listAll();
        
        // 验证是否返回4种卡类型
        assertNotNull(cardTypes);
        assertEquals(4, cardTypes.size());
        
        // 验证卡类型价格是否正确（不依赖中文名称）
        List<Double> expectedPrices = Arrays.asList(299.00, 799.00, 1999.00, 500.00);
        List<Double> actualPrices = cardTypes.stream()
                .map(ct -> ct.getPrice().doubleValue())
                .sorted()
                .collect(Collectors.toList());
        
        // 对预期价格进行排序，以便比较
        Collections.sort(expectedPrices);
        
        // 验证价格是否匹配
        assertEquals(expectedPrices, actualPrices, "卡类型价格不匹配");
        
        // 验证卡类型的其他属性
        long unlimitedTimeCards = cardTypes.stream()
                .filter(ct -> ct.getValidDays() != null && ct.getTotalTimes() == null)
                .count();
        assertEquals(3, unlimitedTimeCards, "无限次卡数量不正确");
        
        long limitedTimesCards = cardTypes.stream()
                .filter(ct -> ct.getValidDays() == null && ct.getTotalTimes() != null)
                .count();
        assertEquals(1, limitedTimesCards, "有限次卡数量不正确");
        
        // 验证10次卡的存在
        boolean hasTenTimesCard = cardTypes.stream()
                .anyMatch(ct -> ct.getTotalTimes() != null && ct.getTotalTimes() == 10);
        assertTrue(hasTenTimesCard, "未找到10次卡");
    }
}
