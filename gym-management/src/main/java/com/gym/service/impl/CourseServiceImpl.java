package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CourseDTO;
import com.gym.entity.Course;
import com.gym.entity.Coach;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.CoachMapper;
import com.gym.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class CourseServiceImpl implements CourseService {
    
    private static final Logger logger = LoggerFactory.getLogger(CourseServiceImpl.class);
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CoachMapper coachMapper;

    @Override
    public Page<Course> list(int pageNum, int pageSize, String name) {
        logger.info("获取课程列表，页码: {}, 每页大小: {}, 名称: {}", pageNum, pageSize, name);
        
        // 创建分页对象
        Page<Course> page = new Page<>(pageNum, pageSize);
        
        // 创建查询条件
        LambdaQueryWrapper<Course> queryWrapper = Wrappers.lambdaQuery(Course.class);
        
        // 添加名称搜索条件
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Course::getName, name);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(Course::getCreateTime);
        
        // 执行分页查询
        return courseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Course add(CourseDTO courseDTO) {
        logger.info("添加课程: {}", courseDTO);
        
        // 检查教练是否存在
        Coach coach = coachMapper.selectById(courseDTO.getCoachId());
        Assert.notNull(coach, "教练不存在");
        
        Course course = new Course();
        
        // 设置基本信息
        course.setName(courseDTO.getName());
        course.setDescription(courseDTO.getDescription());
        course.setTeacher(coach.getName());
        course.setDuration(courseDTO.getDuration());
        course.setStatus("active");
        
        courseMapper.insert(course);
        logger.info("课程添加成功: {}", course);
        return course;
    }

    @Override
    public Course update(Long id, CourseDTO courseDTO) {
        logger.info("更新课程，ID: {}, 数据: {}", id, courseDTO);
        
        // 检查课程是否存在
        Course existingCourse = courseMapper.selectById(id);
        Assert.notNull(existingCourse, "课程不存在");
        
        // 检查教练是否存在
        Coach coach = coachMapper.selectById(courseDTO.getCoachId());
        Assert.notNull(coach, "教练不存在");
        
        // 更新基本信息
        existingCourse.setName(courseDTO.getName());
        existingCourse.setDescription(courseDTO.getDescription());
        existingCourse.setTeacher(coach.getName());
        existingCourse.setDuration(courseDTO.getDuration());
        
        courseMapper.updateById(existingCourse);
        logger.info("课程更新成功: {}", existingCourse);
        return existingCourse;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("删除课程，ID: {}", id);
        
        // 检查课程是否存在
        Course existingCourse = courseMapper.selectById(id);
        Assert.notNull(existingCourse, "课程不存在");
        
        // 删除课程
        int result = courseMapper.deleteById(id);
        logger.info("课程删除成功，ID: {}", id);
        return result > 0;
    }
}