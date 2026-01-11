package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface BookingMapper extends BaseMapper<Booking> {
    List<Booking> selectByMemberId(@Param("memberId") Long memberId);
    List<Booking> selectByScheduleId(@Param("scheduleId") Long scheduleId);
    
    @Select("SELECT c.name as courseName, COUNT(b.id) as bookingsCount, " +
           "SUM(CASE WHEN b.status = 'checked_in' THEN 1 ELSE 0 END) as checkedInCount " +
           "FROM bookings b " +
           "JOIN schedules s ON b.schedule_id = s.id " +
           "JOIN courses c ON s.course_id = c.id " +
           "WHERE b.create_time >= #{startDate} AND b.create_time <= #{endDate} " +
           "GROUP BY c.name")
    List<Map<String, Object>> selectCourseHeat(@Param("startDate") Date startDate,
                                              @Param("endDate") Date endDate);
    
    @Select("SELECT COUNT(*) FROM bookings WHERE DATE(create_time) = CURRENT_DATE")
    int countBookingsToday();
    
    @Select("SELECT COUNT(*) FROM bookings WHERE status = 'checked_in' AND DATE(create_time) = CURRENT_DATE")
    int countCheckinsToday();
}
