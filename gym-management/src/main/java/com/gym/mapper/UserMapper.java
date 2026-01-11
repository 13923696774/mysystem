package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT * FROM users WHERE username = #{username} AND is_deleted = 0")
    User selectByUsername(@Param("username") String username);
    
    @Select("SELECT * FROM users WHERE phone = #{phone} AND is_deleted = 0")
    User selectByPhone(@Param("phone") String phone);
    
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count " +
           "FROM users WHERE role = 'member' AND create_time >= #{startDate} " +
           "AND create_time <= #{endDate} GROUP BY DATE(create_time)")
    List<Map<String, Object>> selectMemberGrowth(@Param("startDate") Date startDate,
                                               @Param("endDate") Date endDate);

    @Select("SELECT COUNT(*) FROM users WHERE role = 'member' AND is_deleted = 0 AND create_time <= #{date}")
    Integer countMembersByDate(@Param("date") Date date);
    
    @Select("SELECT COUNT(*) FROM users WHERE role = 'member' AND is_deleted = 0 AND DATE(create_time) = CURRENT_DATE")
    int countNewMembersToday();
}