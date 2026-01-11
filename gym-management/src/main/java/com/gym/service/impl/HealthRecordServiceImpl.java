package com.gym.service.impl;

import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.gym.common.Result;
import com.gym.dto.HealthRecordDTO;
import com.gym.entity.HealthRecord;
import com.gym.entity.User;
import com.gym.exception.BusinessException;
import com.gym.mapper.HealthRecordMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.HealthRecordService;
import com.gym.service.LogService;
import com.gym.vo.HealthTrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class HealthRecordServiceImpl implements HealthRecordService {
    
    @Autowired
    private HealthRecordMapper healthRecordMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private LogService logService;
    
    @Override
    @Transactional
    public Result addHealthRecord(HealthRecordDTO dto, Long operatorId) {
        // 1. 验证操作者是否为员工或管理员
        User operator = userMapper.selectById(operatorId);
        if (operator == null) {
            throw new BusinessException("操作人不存在");
        }
        
        // 这里需要注意角色值的大小写，根据数据库实际存储的角色值调整
        if (!"STAFF".equals(operator.getRole()) && !"ADMIN".equals(operator.getRole())) {
            throw new BusinessException("只有员工或管理员可以录入健康数据");
        }
        
        // 2. 验证会员是否存在
        User member = userMapper.selectById(dto.getMemberId());
        if (member == null || !"MEMBER".equals(member.getRole())) {
            throw new BusinessException("会员不存在");
        }
        
        // 3. 验证数据合理性
        if (dto.getWeight() != null && dto.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("体重必须大于0");
        }
        
        if (dto.getBodyFat() != null) {
            if (dto.getBodyFat().compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("体脂率不能小于0");
            }
            if (dto.getBodyFat().compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException("体脂率不能大于100");
            }
        }
        
        // 4. 创建健康记录
        HealthRecord record = new HealthRecord();
        record.setMemberId(dto.getMemberId());
        record.setRecordDate(dto.getRecordDate() != null ? dto.getRecordDate() : LocalDate.now());
        record.setWeight(dto.getWeight());
        record.setBodyFat(dto.getBodyFat());
        record.setOperatorId(operatorId);
        
        try {
            healthRecordMapper.insert(record);
        } catch (MybatisPlusException e) {
            throw new BusinessException("健康数据录入失败：" + e.getMessage());
        }
        
        // 5. 记录操作日志
        logService.logOperation(operatorId, "add_health_record",
                                String.format("为会员%s录入健康数据", member.getRealName() != null ? member.getRealName() : member.getUsername()));
        
        return Result.success("健康数据录入成功");
    }
    
    @Override
    public Result getMemberHealthRecords(Long memberId, Long requestUserId) {
        // 权限验证：会员只能查看自己的数据，员工和管理员可以查看所有
        User requester = userMapper.selectById(requestUserId);
        if (requester == null) {
            throw new BusinessException("请求用户不存在");
        }
        
        // 会员只能查看自己的数据
        if ("MEMBER".equals(requester.getRole()) && !memberId.equals(requestUserId)) {
            throw new AccessDeniedException("只能查看自己的健康数据");
        }
        
        // 验证会员是否存在
        User member = userMapper.selectById(memberId);
        if (member == null || !"MEMBER".equals(member.getRole())) {
            throw new BusinessException("会员不存在");
        }
        
        List<HealthRecord> records = healthRecordMapper.selectByMemberId(memberId);
        return Result.success(records);
    }
    
    @Override
    public Result getHealthTrend(Long memberId) {
        // 验证会员是否存在
        User member = userMapper.selectById(memberId);
        if (member == null || !"MEMBER".equals(member.getRole())) {
            throw new BusinessException("会员不存在");
        }
        
        // 获取最近10次记录，用于展示趋势
        List<HealthRecord> recentRecords = healthRecordMapper.selectLatestRecords(memberId, 10);
        HealthTrendVO trendVO = HealthTrendVO.fromRecords(recentRecords);
        return Result.success(trendVO);
    }
}