package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {
    @Update("UPDATE schedules SET booked_count = booked_count + 1 " +
            "WHERE id = #{id} AND booked_count < " +
            "(SELECT max_capacity FROM courses WHERE id = " +
            "(SELECT course_id FROM schedules WHERE id = #{id}))")
    int updateBookedCount(@Param("id") Long id, @Param("currentCount") Integer currentCount);
    
    @Update("UPDATE schedules SET booked_count = booked_count - 1 WHERE id = #{id} AND booked_count > 0")
    int decreaseBookedCount(@Param("id") Long id);
}