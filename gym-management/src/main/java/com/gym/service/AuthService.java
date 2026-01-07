package com.gym.service;

import com.gym.dto.RegisterDTO;
import com.gym.dto.UserInfoDTO;

public interface AuthService {
    
    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 注册成功后的用户信息和token
     */
    UserInfoDTO register(RegisterDTO registerDTO);
}