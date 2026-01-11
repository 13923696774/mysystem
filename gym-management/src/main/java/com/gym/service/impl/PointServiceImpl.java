package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.gym.common.Result;
import com.gym.entity.Gift;
import com.gym.entity.PointRecord;
import com.gym.entity.User;
import com.gym.exception.BusinessException;
import com.gym.mapper.GiftMapper;
import com.gym.mapper.PointRecordMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.PointService;
import com.gym.service.LogService;
import com.gym.vo.PointsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PointServiceImpl implements PointService {
    
    @Autowired
    private PointRecordMapper pointRecordMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private LogService logService;
    
    @Autowired
    private GiftMapper giftMapper;
    
    @Override
    @Transactional
    public Result signIn(Long memberId) {
        // 1. 验证会员是否存在
        User member = userMapper.selectById(memberId);
        if (member == null || !"MEMBER".equals(member.getRole())) {
            throw new BusinessException("会员不存在");
        }
        
        // 2. 检查今天是否已经签到过
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayStr = today.format(formatter);
        
        Long count = pointRecordMapper.selectCount(
            new QueryWrapper<PointRecord>()
                .eq("member_id", memberId)
                .apply("DATE(create_time) = DATE('{0}')", todayStr)
                .eq("reason", "签到")
        );
        
        if (count > 0) {
            throw new BusinessException("今天已经签到过了");
        }
        
        // 3. 签到积分规则（固定10分）
        int points = 10;
        
        // 4. 创建积分记录
        PointRecord record = new PointRecord();
        record.setMemberId(memberId);
        record.setPoints(points);
        record.setReason("签到");
        record.setSourceDesc("每日签到");
        record.setCreateTime(LocalDateTime.now());
        
        try {
            pointRecordMapper.insert(record);
        } catch (MybatisPlusException e) {
            throw new BusinessException("积分记录创建失败：" + e.getMessage());
        }
        
        // 5. 更新会员总积分
        Integer currentPoints = member.getPoints();
        member.setPoints(currentPoints + points);
        try {
            userMapper.updateById(member);
        } catch (MybatisPlusException e) {
            throw new BusinessException("会员积分更新失败：" + e.getMessage());
        }
        
        // 6. 记录操作日志
        logService.logOperation(memberId, "sign_in", "签到获得" + points + "积分");
        
        return Result.success(points);
    }
    
    @Override
    public Result getMemberPoints(Long memberId) {
        // 1. 验证会员是否存在
        User member = userMapper.selectById(memberId);
        if (member == null || !"MEMBER".equals(member.getRole())) {
            throw new BusinessException("会员不存在");
        }
        
        // 2. 获取积分明细
        List<PointRecord> records = pointRecordMapper.selectByMemberId(memberId);
        
        // 3. 创建积分VO
        PointsVO vo = new PointsVO();
        vo.setTotalPoints(member.getPoints());
        vo.setRecords(records);
        
        return Result.success(vo);
    }
    
    @Override
    @Transactional
    public Result exchangeGift(Long memberId, Long giftId) {
        // 1. 验证礼品是否存在且上架
        Gift gift = giftMapper.selectById(giftId);
        if (gift == null || gift.getIsActive() == null || !gift.getIsActive().equals(1)) {
            throw new BusinessException("礼品不存在或已下架");
        }
        
        // 2. 验证库存
        if (gift.getStock() == null || gift.getStock() <= 0) {
            throw new BusinessException("礼品库存不足");
        }
        
        // 3. 验证会员积分是否足够
        User member = userMapper.selectById(memberId);
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        
        Integer memberPoints = member.getPoints() != null ? member.getPoints() : 0;
        Integer requiredPoints = gift.getPointsRequired() != null ? gift.getPointsRequired() : 0;
        
        if (memberPoints < requiredPoints) {
            throw new BusinessException("积分不足，需要" + requiredPoints + "积分");
        }
        
        // 4. 创建兑换记录（创建新表exchange_records或简化处理）
        // 这里简化：直接记录积分扣除和库存减少
        
        // 5. 扣除会员积分
        int newPoints = memberPoints - requiredPoints;
        member.setPoints(newPoints);
        try {
            userMapper.updateById(member);
        } catch (MybatisPlusException e) {
            throw new BusinessException("会员积分更新失败：" + e.getMessage());
        }
        
        // 6. 记录积分扣除
        PointRecord deduction = new PointRecord();
        deduction.setMemberId(memberId);
        deduction.setPoints(-requiredPoints); // 负数表示扣除
        deduction.setReason("礼品兑换");
        deduction.setSourceDesc("兑换礼品：" + gift.getName());
        deduction.setCreateTime(LocalDateTime.now());
        
        try {
            pointRecordMapper.insert(deduction);
        } catch (MybatisPlusException e) {
            throw new BusinessException("积分记录创建失败：" + e.getMessage());
        }
        
        // 7. 减少礼品库存
        gift.setStock(gift.getStock() - 1);
        try {
            giftMapper.updateById(gift);
        } catch (MybatisPlusException e) {
            throw new BusinessException("礼品库存更新失败：" + e.getMessage());
        }
        
        // 8. 记录操作日志
        logService.logOperation(memberId, "exchange_gift",
                                String.format("兑换礼品%s，消耗%d积分",
                                             gift.getName(), requiredPoints));
        
        return Result.success(gift.getName());
    }
}