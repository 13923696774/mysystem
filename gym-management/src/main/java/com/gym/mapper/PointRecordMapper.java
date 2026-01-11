package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.PointRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecord> {
    
    @Select("SELECT SUM(points) FROM point_records WHERE member_id = #{memberId}")
    Integer sumPointsByMemberId(@Param("memberId") Long memberId);
    
    @Select("SELECT * FROM point_records WHERE member_id = #{memberId} ORDER BY create_time DESC")
    List<PointRecord> selectByMemberId(@Param("memberId") Long memberId);
}