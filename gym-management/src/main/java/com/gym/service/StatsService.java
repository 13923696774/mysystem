package com.gym.service;

import com.gym.vo.AttendanceStatsVO;
import com.gym.vo.CourseHeatStatsVO;
import com.gym.vo.IncomeTrendVO;
import com.gym.vo.MemberGrowthStatsVO;
import java.util.List;
import java.util.Map;

public interface StatsService {
    Map<String, Object> getHomepageStats();
    MemberGrowthStatsVO getMemberGrowthStats(String startDateStr, String endDateStr);
    CourseHeatStatsVO getCourseHeatStats(String startDateStr, String endDateStr);
    IncomeTrendVO getIncomeTrend(String startDateStr, String endDateStr);
    List<AttendanceStatsVO> getAttendanceStats(String startDateStr, String endDateStr);
}
