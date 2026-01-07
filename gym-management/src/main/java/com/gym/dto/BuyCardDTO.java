package com.gym.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class BuyCardDTO {
    
    @NotNull(message = "卡类型ID不能为空")
    private Long cardTypeId;
}
