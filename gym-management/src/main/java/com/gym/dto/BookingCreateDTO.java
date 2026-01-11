package com.gym.dto;

import jakarta.validation.constraints.NotNull;

public class BookingCreateDTO {
    
    @NotNull(message = "排班ID不能为空")
    private Long scheduleId;
    
    @NotNull(message = "会员卡ID不能为空")
    private Long cardUsedId;

    // Getters and Setters
    public Long getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(Long scheduleId) {
        this.scheduleId = scheduleId;
    }

    public Long getCardUsedId() {
        return cardUsedId;
    }

    public void setCardUsedId(Long cardUsedId) {
        this.cardUsedId = cardUsedId;
    }
}