package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("health_records")
public class HealthRecords {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    @TableField("record_date")
    private LocalDate recordDate;
    
    private BigDecimal weight;
    
    @TableField("body_fat")
    private BigDecimal bodyFat;
    
    @TableField("operator_id")
    private Long operatorId;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}