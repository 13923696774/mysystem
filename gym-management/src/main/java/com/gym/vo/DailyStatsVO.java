package com.gym.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DailyStatsVO {
    private Integer hour;
    private Integer count;
    private BigDecimal amount;
}