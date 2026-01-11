package com.gym.dto;

import jakarta.validation.constraints.NotBlank;
public class CoachDTO {
    
    @NotBlank(message = "教练姓名不能为空")
    private String name;
    
    private String phone;
    
    private String specialty;

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getSpecialty() {
        return specialty;
    }
}