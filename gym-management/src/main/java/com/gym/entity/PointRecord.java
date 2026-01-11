package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_records")
public class PointRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    private Integer points;
    
    private String reason;
    
    @TableField("source_desc")
    private String sourceDesc;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    // 关联会员信息
    @TableField(exist = false)
    private User member;
}