package com.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("bookings")
public class Booking {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("member_id")
    private Long memberId;
    
    @TableField("schedule_id")
    private Long scheduleId;
    
    @TableField("card_used_id")
    private Long cardUsedId;
    
    private String status;
    
    @TableField("book_time")
    private LocalDateTime bookTime;
    
    @TableField("checkin_time")
    private LocalDateTime checkinTime;
}
