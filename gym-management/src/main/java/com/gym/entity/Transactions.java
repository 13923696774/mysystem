package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("transactions")
public class Transactions {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    private String type;
    
    private BigDecimal amount;
    
    @TableField("payment_method")
    private String paymentMethod;
    
    private String description;
    
    private String status;
    
    @TableField("create_time")
    private LocalDateTime createTime;
}