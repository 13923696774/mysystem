package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("card_types")
public class CardType {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private BigDecimal price;
    
    @TableField("valid_days")
    private Integer validDays;
    
    @TableField("total_times")
    private Integer totalTimes;
    
    private String description;
    
    @TableField("is_deleted")
    @TableLogic
    private Integer isDeleted;
    
    private String status;
}