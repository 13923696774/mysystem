package com.gym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CourseDTO;
import com.gym.entity.Course;



public interface CourseService {
    
    /**
     * 获取所有课程（分页，可按名称搜索）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param name 课程名称（可选）
     * @return 分页课程列表
     */
    Page<Course> list(int pageNum, int pageSize, String name);
    
    /**
     * 添加课程
     * @param courseDTO 课程信息
     * @return 添加后的课程
     */
    Course add(CourseDTO courseDTO);
    
    /**
     * 更新课程
     * @param id 课程ID
     * @param courseDTO 课程信息
     * @return 更新后的课程
     */
    Course update(Long id, CourseDTO courseDTO);
    
    /**
     * 删除课程
     * @param id 课程ID
     * @return 删除结果
     */
    boolean delete(Long id);
}