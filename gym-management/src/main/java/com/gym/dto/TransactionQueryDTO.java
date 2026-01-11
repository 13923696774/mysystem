package com.gym.dto;

import lombok.Data;

@Data
public class TransactionQueryDTO {
    private String type;
    private String startDate;
    private String endDate;
    private Integer page;
    private Integer size;
}