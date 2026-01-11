package com.gym.vo;

import com.gym.entity.PointRecord;
import lombok.Data;

import java.util.List;

@Data
public class PointsVO {
    
    /**
     * 总积分
     */
    private Integer totalPoints;
    
    /**
     * 积分明细列表
     */
    private List<PointRecord> records;
    
    public PointsVO() {
        this.totalPoints = 0;
    }
}