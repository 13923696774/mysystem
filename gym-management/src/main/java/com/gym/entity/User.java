package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    @TableField("real_name")
    private String realName;
    
    private String phone;
    
    private String role;
    
    private BigDecimal balance;
    
    private Integer points;
    
    @TableField("created_at")
    private LocalDateTime createTime;
    
    @TableField("updated_at")
    private LocalDateTime updateTime;
    
    @TableField("is_deleted")
    private Integer isDeleted;
}