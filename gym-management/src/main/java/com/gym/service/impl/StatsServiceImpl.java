package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gym.entity.User;
import com.gym.mapper.BookingMapper;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.TransactionMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.StatsService;
import com.gym.vo.AttendanceStatsVO;
import com.gym.vo.CourseHeatVO;
import com.gym.vo.CourseHeatStatsVO;
import com.gym.vo.IncomeStatsVO;
import com.gym.vo.IncomeTrendVO;
import com.gym.vo.MemberGrowthVO;
import com.gym.vo.MemberGrowthStatsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsServiceImpl implements StatsService {
    
    private static final Logger logger = LoggerFactory.getLogger(StatsServiceImpl.class);
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private TransactionMapper transactionMapper;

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

    /**
     * 解析日期字符串，如果解析失败则使用默认值
     */
    private Date parseDate(String dateStr, Date defaultValue) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            logger.error("解析日期失败: {}", dateStr, e);
            return defaultValue;
        }
    }

    /**
     * 格式化日期为字符串
     */
    private String formatDate(Date date, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * 添加指定天数
     */
    private Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    @Override
    public MemberGrowthStatsVO getMemberGrowthStats(String startDateStr, String endDateStr) {
        // 1. 解析日期范围，默认最近30天
        Date startDate = parseDate(startDateStr, addDays(new Date(), -30));
        Date endDate = parseDate(endDateStr, new Date());
        
        // 2. 查询会员增长数据
        List<Map<String, Object>> rawData = userMapper.selectMemberGrowth(startDate, endDate);
        
        // 3. 处理数据，填充缺失日期
        List<MemberGrowthVO> dailyStats = new ArrayList<>();
        Date current = startDate;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        
        while (!current.after(endDate)) {
            // 查找当天的数据
            String currentDateStr = formatDate(current, "yyyy-MM-dd");
            Map<String, Object> dayData = rawData.stream()
                .filter(map -> currentDateStr.equals(formatDate((Date) map.get("date"), "yyyy-MM-dd")))
                .findFirst()
                .orElse(null);
            
            MemberGrowthVO vo = new MemberGrowthVO();
            vo.setDate(current);
            if (dayData != null) {
                vo.setNewMembers(((Long) dayData.get("count")).intValue());
            } else {
                vo.setNewMembers(0);
            }
            
            // 计算累计会员数
            Integer totalMembers = userMapper.countMembersByDate(current);
            vo.setTotalMembers(totalMembers);
            
            dailyStats.add(vo);
            
            // 下一天
            calendar.add(Calendar.DATE, 1);
            current = calendar.getTime();
        }
        
        // 4. 封装返回结果
        MemberGrowthStatsVO result = new MemberGrowthStatsVO();
        result.setStartDate(formatDate(startDate, "yyyy-MM-dd"));
        result.setEndDate(formatDate(endDate, "yyyy-MM-dd"));
        result.setDailyStats(dailyStats);
        
        return result;
    }

    @Override
    public CourseHeatStatsVO getCourseHeatStats(String startDateStr, String endDateStr) {
        Date startDate = parseDate(startDateStr, addDays(new Date(), -30));
        Date endDate = parseDate(endDateStr, new Date());
        
        List<Map<String, Object>> rawData = bookingMapper.selectCourseHeat(startDate, endDate);
        
        List<CourseHeatVO> courseStats = rawData.stream()
            .map(map -> {
                CourseHeatVO vo = new CourseHeatVO();
                vo.setCourseName((String) map.get("courseName"));
                vo.setBookingsCount(((Long) map.get("bookingsCount")).intValue());
                
                Long checkedInCount = (Long) map.get("checkedInCount");
                Double attendanceRate = vo.getBookingsCount() > 0 ?
                    checkedInCount.doubleValue() / vo.getBookingsCount() * 100 : 0;
                vo.setAttendanceRate(BigDecimal.valueOf(attendanceRate));
                
                return vo;
            })
            .collect(Collectors.toList());
        
        // 按预约次数排序
        courseStats.sort((a, b) -> b.getBookingsCount() - a.getBookingsCount());
        
        CourseHeatStatsVO result = new CourseHeatStatsVO();
        result.setCourseStats(courseStats);
        result.setStartDate(formatDate(startDate, "yyyy-MM-dd"));
        result.setEndDate(formatDate(endDate, "yyyy-MM-dd"));
        
        return result;
    }

    @Override
    public IncomeTrendVO getIncomeTrend(String startDateStr, String endDateStr) {
        // 1. 解析日期范围，默认最近30天
        Date startDate = parseDate(startDateStr, addDays(new Date(), -30));
        Date endDate = parseDate(endDateStr, new Date());
        
        // 2. 查询收入数据
        List<Map<String, Object>> rawData = transactionMapper.selectIncomeTrend(startDate, endDate);
        
        // 3. 处理数据，填充缺失日期
        List<IncomeStatsVO> dailyStats = new ArrayList<>();
        Date current = startDate;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        
        while (!current.after(endDate)) {
            // 查找当天的数据
            String currentDateStr = formatDate(current, "yyyy-MM-dd");
            Map<String, Object> dayData = rawData.stream()
                .filter(map -> currentDateStr.equals(formatDate((Date) map.get("date"), "yyyy-MM-dd")))
                .findFirst()
                .orElse(null);
            
            IncomeStatsVO vo = new IncomeStatsVO();
            vo.setDate(current);
            if (dayData != null) {
                vo.setRechargeAmount((BigDecimal) dayData.get("rechargeAmount"));
                vo.setConsumeAmount((BigDecimal) dayData.get("consumeAmount"));
            } else {
                vo.setRechargeAmount(BigDecimal.ZERO);
                vo.setConsumeAmount(BigDecimal.ZERO);
            }
            
            // 计算净收入
            vo.setNetIncome(vo.getRechargeAmount().subtract(vo.getConsumeAmount()));
            
            dailyStats.add(vo);
            
            // 下一天
            calendar.add(Calendar.DATE, 1);
            current = calendar.getTime();
        }
        
        // 4. 封装返回结果
        IncomeTrendVO result = new IncomeTrendVO();
        result.setStartDate(formatDate(startDate, "yyyy-MM-dd"));
        result.setEndDate(formatDate(endDate, "yyyy-MM-dd"));
        result.setDailyStats(dailyStats);
        
        return result;
    }

    @Override
    public List<AttendanceStatsVO> getAttendanceStats(String startDateStr, String endDateStr) {
        // 1. 解析日期范围，默认最近30天
        Date startDate = parseDate(startDateStr, addDays(new Date(), -30));
        Date endDate = parseDate(endDateStr, new Date());
        
        // 2. 查询预约和签到数据
        List<Map<String, Object>> rawData = bookingMapper.selectCourseHeat(startDate, endDate);
        
        // 3. 处理数据，计算每日出勤率
        List<AttendanceStatsVO> attendanceStats = new ArrayList<>();
        Date current = startDate;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        
        while (!current.after(endDate)) {
            AttendanceStatsVO vo = new AttendanceStatsVO();
            vo.setDate(current);
            
            // 计算当天的总预约数和签到数
            int totalBookings = 0;
            int checkedInCount = 0;
            
            for (Map<String, Object> map : rawData) {
                totalBookings += ((Long) map.get("bookingsCount")).intValue();
                checkedInCount += ((Long) map.get("checkedInCount")).intValue();
            }
            
            vo.setTotalBookings(totalBookings);
            vo.setCheckedInCount(checkedInCount);
            
            // 计算出勤率
            double attendanceRate = totalBookings > 0 ? (double) checkedInCount / totalBookings * 100 : 0;
            vo.setAttendanceRate(BigDecimal.valueOf(attendanceRate));
            
            attendanceStats.add(vo);
            
            // 下一天
            calendar.add(Calendar.DATE, 1);
            current = calendar.getTime();
        }
        
        return attendanceStats;
    }
}
