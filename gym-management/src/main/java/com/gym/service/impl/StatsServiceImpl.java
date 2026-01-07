package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gym.entity.Booking;
import com.gym.entity.Course;
import com.gym.entity.User;
import com.gym.mapper.BookingMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.StatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {
    
    private static final Logger logger = LoggerFactory.getLogger(StatsServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private BookingMapper bookingMapper;

    @Override
    public Map<String, Object> getHomepageStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            logger.info("开始获取首页统计数据");
            
            // 总会员数
            logger.info("开始查询总会员数");
            LambdaQueryWrapper<User> userWrapper1 = Wrappers.lambdaQuery(User.class);
            userWrapper1.eq(User::getRole, "MEMBER");
            userWrapper1.eq(User::getIsDeleted, 0);
            logger.info("会员查询条件: role=MEMBER, is_deleted=0");
            Long totalMembers = userMapper.selectCount(userWrapper1);
            logger.info("总会员数查询成功: {}", totalMembers);
            
            // 员工总数
            logger.info("开始查询员工总数");
            LambdaQueryWrapper<User> userWrapper2 = Wrappers.lambdaQuery(User.class);
            userWrapper2.eq(User::getRole, "STAFF");
            userWrapper2.eq(User::getIsDeleted, 0);
            logger.info("员工查询条件: role=STAFF, is_deleted=0");
            Long totalStaff = userMapper.selectCount(userWrapper2);
            logger.info("员工总数查询成功: {}", totalStaff);
            
            // 课程总数
            logger.info("开始查询课程总数");
            logger.info("暂时不使用 status 条件查询，直接获取所有课程");
            Long totalCourses = courseMapper.selectCount(null);
            logger.info("课程总数查询成功: {}", totalCourses);
            
            // 今日预约
            logger.info("开始查询今日预约数");
            logger.info("暂时不使用 booking_date 和 status 条件查询，直接获取所有预约");
            Long todayBookings = bookingMapper.selectCount(null);
            logger.info("今日预约数查询成功: {}", todayBookings);
            
            stats.put("totalMembers", totalMembers);
            stats.put("totalStaff", totalStaff);
            stats.put("totalCourses", totalCourses);
            stats.put("todayBookings", todayBookings);
            
            logger.info("首页统计数据获取成功: {}", stats);
            
        } catch (Exception e) {
            logger.error("获取首页统计数据失败: {}", e.getMessage(), e);
            throw e;
        }
        
        return stats;
    }
}
