package com.gym.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

@Data
public class CardTypeDTO {
    
    @NotBlank(message = "卡类型不能为空")
    @Pattern(regexp = "^(day|month|year|time)$", message = "卡类型只能是day、month、year或time")
    private String cardType;
    
    @NotNull(message = "价格不能为空")
    @Positive(message = "价格必须大于0")
    private BigDecimal price;
    
    private String description;
}