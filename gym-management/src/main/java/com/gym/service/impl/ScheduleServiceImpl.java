package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.ScheduleDTO;
import com.gym.entity.Course;
import com.gym.entity.Coach;
import com.gym.entity.Schedule;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.CoachMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ScheduleServiceImpl implements ScheduleService {
    
    private static final Logger logger = LoggerFactory.getLogger(ScheduleServiceImpl.class);
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CoachMapper coachMapper;

    @Override
    public Page<Schedule> list(int pageNum, int pageSize, LocalDate date) {
        logger.info("获取排班列表，页码: {}, 每页大小: {}, 日期: {}", pageNum, pageSize, date);
        
        // 创建分页对象
        Page<Schedule> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        LambdaQueryWrapper<Schedule> queryWrapper = Wrappers.lambdaQuery(Schedule.class);
        
        // 添加日期筛选条件
        if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            queryWrapper.between(Schedule::getStartTime, startOfDay, endOfDay);
        }
        
        // 按开始时间升序排序
        queryWrapper.orderByAsc(Schedule::getStartTime);
        
        // 执行分页查询
        return scheduleMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Schedule add(ScheduleDTO scheduleDTO) {
        logger.info("添加排班: {}", scheduleDTO);
        
        // 验证时间范围
        Assert.isTrue(scheduleDTO.getStartTime().isBefore(scheduleDTO.getEndTime()), "开始时间必须在结束时间之前");
        
        // 检查课程是否存在
        Course course = courseMapper.selectById(scheduleDTO.getCourseId());
        Assert.notNull(course, "课程不存在");
        
        // 检查教练是否存在
        Coach coach = coachMapper.selectById(scheduleDTO.getCoachId());
        Assert.notNull(coach, "教练不存在");
        
        // 检查时间重叠
        checkTimeOverlap(null, scheduleDTO.getCoachId(), scheduleDTO.getStartTime(), scheduleDTO.getEndTime());
        
        Schedule schedule = new Schedule();
        
        // 设置排班信息
        schedule.setCourseId(scheduleDTO.getCourseId());
        schedule.setCoachId(scheduleDTO.getCoachId());
        schedule.setStartTime(scheduleDTO.getStartTime());
        schedule.setEndTime(scheduleDTO.getEndTime());
        schedule.setMaxCapacity(scheduleDTO.getMaxCapacity());
        schedule.setBookedCount(0);
        schedule.setStatus("active");
        
        scheduleMapper.insert(schedule);
        logger.info("排班添加成功: {}", schedule);
        return schedule;
    }

    @Override
    public Schedule update(Long id, ScheduleDTO scheduleDTO) {
        logger.info("更新排班，ID: {}, 数据: {}", id, scheduleDTO);
        
        // 检查排班是否存在
        Schedule existingSchedule = scheduleMapper.selectById(id);
        Assert.notNull(existingSchedule, "排班不存在");
        
        // 验证时间范围
        Assert.isTrue(scheduleDTO.getStartTime().isBefore(scheduleDTO.getEndTime()), "开始时间必须在结束时间之前");
        
        // 检查课程是否存在
        Course course = courseMapper.selectById(scheduleDTO.getCourseId());
        Assert.notNull(course, "课程不存在");
        
        // 检查教练是否存在
        Coach coach = coachMapper.selectById(scheduleDTO.getCoachId());
        Assert.notNull(coach, "教练不存在");
        
        // 检查时间重叠（排除当前排班）
        checkTimeOverlap(id, scheduleDTO.getCoachId(), scheduleDTO.getStartTime(), scheduleDTO.getEndTime());
        
        // 更新排班信息
        existingSchedule.setCourseId(scheduleDTO.getCourseId());
        existingSchedule.setCoachId(scheduleDTO.getCoachId());
        existingSchedule.setStartTime(scheduleDTO.getStartTime());
        existingSchedule.setEndTime(scheduleDTO.getEndTime());
        existingSchedule.setMaxCapacity(scheduleDTO.getMaxCapacity());
        
        scheduleMapper.updateById(existingSchedule);
        logger.info("排班更新成功: {}", existingSchedule);
        return existingSchedule;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("删除排班，ID: {}", id);
        
        // 检查排班是否存在
        Schedule existingSchedule = scheduleMapper.selectById(id);
        Assert.notNull(existingSchedule, "排班不存在");
        
        // 删除排班
        int result = scheduleMapper.deleteById(id);
        logger.info("排班删除成功，ID: {}", id);
        return result > 0;
    }

    @Override
    public Page<Schedule> memberList(int pageNum, int pageSize, LocalDate date) {
        logger.info("会员获取可预约排班列表，页码: {}, 每页大小: {}, 日期: {}", pageNum, pageSize, date);
        
        // 创建分页对象
        Page<Schedule> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        LambdaQueryWrapper<Schedule> queryWrapper = Wrappers.lambdaQuery(Schedule.class);
        
        // 添加日期筛选条件
        if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(23, 59, 59);
            queryWrapper.between(Schedule::getStartTime, startOfDay, endOfDay);
        }
        
        // 只显示活跃状态的排班
        queryWrapper.eq(Schedule::getStatus, "active");
        
        // 只显示未过期的排班
        queryWrapper.ge(Schedule::getStartTime, LocalDateTime.now());
        
        // 按开始时间升序排序
        queryWrapper.orderByAsc(Schedule::getStartTime);
        
        // 执行分页查询
        return scheduleMapper.selectPage(page, queryWrapper);
    }
    
    /**
     * 检查时间重叠
     * @param excludeId 排除的排班ID（更新时使用）
     * @param coachId 教练ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    private void checkTimeOverlap(Long excludeId, Long coachId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<Schedule> queryWrapper = Wrappers.lambdaQuery(Schedule.class);
        
        // 同一教练
        queryWrapper.eq(Schedule::getCoachId, coachId);
        
        // 活跃状态的排班
        queryWrapper.eq(Schedule::getStatus, "active");
        
        // 时间重叠条件
        queryWrapper.and(wrapper -> wrapper
            .between(Schedule::getStartTime, startTime, endTime) // 新排班开始时间在现有排班时间范围内
            .or()
            .between(Schedule::getEndTime, startTime, endTime) // 新排班结束时间在现有排班时间范围内
            .or()
            .and(w -> w.le(Schedule::getStartTime, startTime).ge(Schedule::getEndTime, endTime)) // 现有排班完全包含新排班
        );
        
        // 排除当前排班（更新时使用）
        if (excludeId != null) {
            queryWrapper.ne(Schedule::getId, excludeId);
        }
        
        // 检查是否存在重叠排班
        Long count = scheduleMapper.selectCount(queryWrapper);
        Assert.isTrue(count == 0, "该教练在所选时间段已有排班，请选择其他时间");
    }
}