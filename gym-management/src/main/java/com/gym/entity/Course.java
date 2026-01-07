package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("courses")
public class Course {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    @TableField("coach_id")
    private Long coachId;
    
    @TableField("max_capacity")
    private Integer maxCapacity;
    
    private Integer duration;
    
    private String description;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}
