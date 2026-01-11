package com.gym.controller;

import com.gym.common.Result;
import com.gym.mapper.BookingMapper;
import com.gym.mapper.TransactionMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.StatsService;
import com.gym.vo.DashboardStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    
    @Autowired
    private StatsService statsService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BookingMapper bookingMapper;
    
    @Autowired
    private TransactionMapper transactionMapper;
    
    @GetMapping("/homepage")
    public Result<Map<String, Object>> getHomepageStats() {
        Map<String, Object> stats = statsService.getHomepageStats();
        return Result.success(stats);
    }
    
    @GetMapping("/member-growth")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public Result getMemberGrowthStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statsService.getMemberGrowthStats(startDate, endDate));
    }
    
    @GetMapping("/course-heat")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public Result getCourseHeatStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statsService.getCourseHeatStats(startDate, endDate));
    }
    
    @GetMapping("/income-trend")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public Result getIncomeTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statsService.getIncomeTrend(startDate, endDate));
    }
    
    @GetMapping("/attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public Result getAttendanceStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statsService.getAttendanceStats(startDate, endDate));
    }
    
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public Result getDashboardStats() {
        // 返回今日关键指标：新增会员、今日预约、今日收入、今日签到
        DashboardStatsVO dashboardStats = new DashboardStatsVO();
        
        // 今日新增会员
        int newMembersToday = userMapper.countNewMembersToday();
        dashboardStats.setNewMembersToday(newMembersToday);
        
        // 今日预约数
        int bookingsToday = bookingMapper.countBookingsToday();
        dashboardStats.setBookingsToday(bookingsToday);
        
        // 今日收入
        BigDecimal incomeToday = transactionMapper.sumIncomeToday();
        dashboardStats.setIncomeToday(incomeToday != null ? incomeToday : BigDecimal.ZERO);
        
        // 今日签到数
        int checkinsToday = bookingMapper.countCheckinsToday();
        dashboardStats.setCheckinsToday(checkinsToday);
        
        return Result.success(dashboardStats);
    }
}
