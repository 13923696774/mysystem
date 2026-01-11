package com.gym.dto;

import jakarta.validation.constraints.NotNull;
public class BuyCardDTO {
    
    @NotNull(message = "卡类型ID不能为空")
    private Long cardTypeId;

    public Long getCardTypeId() {
        return cardTypeId;
    }
}
