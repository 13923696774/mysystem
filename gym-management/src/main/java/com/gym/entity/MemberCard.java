package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("member_cards")
public class MemberCard {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    @TableField("card_type_id")
    private Long cardTypeId;
    
    @TableField("card_no")
    private String cardNo;
    
    @TableField("start_date")
    private LocalDate startDate;
    
    @TableField("end_date")
    private LocalDate endDate;
    
    @TableField("remaining_times")
    private Integer remainingTimes;
    
    private String status;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private CardType cardType;
}