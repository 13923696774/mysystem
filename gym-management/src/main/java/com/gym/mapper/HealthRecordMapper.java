package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HealthRecordMapper extends BaseMapper<HealthRecord> {
    
    @Select("SELECT * FROM health_records WHERE member_id = #{memberId} ORDER BY record_date DESC")
    List<HealthRecord> selectByMemberId(@Param("memberId") Long memberId);
    
    @Select("SELECT * FROM health_records WHERE member_id = #{memberId} ORDER BY record_date DESC LIMIT #{limit}")
    List<HealthRecord> selectLatestRecords(@Param("memberId") Long memberId, @Param("limit") int limit);
}