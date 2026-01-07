package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_records")
public class PointRecords {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    private Integer points;
    
    private String reason;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}