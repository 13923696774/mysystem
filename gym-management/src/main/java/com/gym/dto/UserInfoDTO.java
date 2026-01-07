package com.gym.dto;

import lombok.Data;

@Data
public class UserInfoDTO {
    
    private Long id;
    
    private String username;
    
    private String role;
    
    private String realName;
    
    private String phone;
    
    private String token;
}