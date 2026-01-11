package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CoachDTO;
import com.gym.entity.Coach;
import com.gym.mapper.CoachMapper;
import com.gym.service.CoachService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class CoachServiceImpl implements CoachService {
    
    private static final Logger logger = LoggerFactory.getLogger(CoachServiceImpl.class);
    
    @Autowired
    private CoachMapper coachMapper;

    @Override
    public Page<Coach> list(int pageNum, int pageSize, String name) {
        logger.info("获取教练列表，页码: {}, 每页大小: {}, 姓名: {}", pageNum, pageSize, name);
        
        // 创建分页对象
        Page<Coach> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        LambdaQueryWrapper<Coach> queryWrapper = Wrappers.lambdaQuery(Coach.class);
        
        // 添加姓名搜索条件
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Coach::getName, name);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(Coach::getCreateTime);
        
        // 执行分页查询
        return coachMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Coach add(CoachDTO coachDTO) {
        logger.info("添加教练: {}", coachDTO);
        
        Coach coach = new Coach();
        
        // 设置教练信息
        coach.setName(coachDTO.getName());
        coach.setPhone(coachDTO.getPhone());
        coach.setSpecialty(coachDTO.getSpecialty());
        coach.setStatus("active");
        
        coachMapper.insert(coach);
        logger.info("教练添加成功: {}", coach);
        return coach;
    }

    @Override
    public Coach update(Long id, CoachDTO coachDTO) {
        logger.info("更新教练，ID: {}, 数据: {}", id, coachDTO);
        
        // 检查教练是否存在
        Coach existingCoach = coachMapper.selectById(id);
        Assert.notNull(existingCoach, "教练不存在");
        
        // 更新教练信息
        existingCoach.setName(coachDTO.getName());
        existingCoach.setPhone(coachDTO.getPhone());
        existingCoach.setSpecialty(coachDTO.getSpecialty());
        
        coachMapper.updateById(existingCoach);
        logger.info("教练更新成功: {}", existingCoach);
        return existingCoach;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("删除教练，ID: {}", id);
        
        // 检查教练是否存在
        Coach existingCoach = coachMapper.selectById(id);
        Assert.notNull(existingCoach, "教练不存在");
        
        // 删除教练
        int result = coachMapper.deleteById(id);
        logger.info("教练删除成功，ID: {}", id);
        return result > 0;
    }
}