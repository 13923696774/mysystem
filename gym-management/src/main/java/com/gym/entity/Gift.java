package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gifts")
public class Gift {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String description;
    
    @TableField("points_required")
    private Integer pointsRequired;
    
    @TableField("image_url")
    private String imageUrl;
    
    private Integer stock;
    
    @TableField("is_active")
    private Integer isActive;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}