package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gym.dto.RegisterDTO;
import com.gym.dto.UserInfoDTO;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.security.JwtUtil;
import com.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    @Transactional
    public UserInfoDTO register(RegisterDTO registerDTO) {
        // 检查用户名是否已存在
        QueryWrapper<User> usernameWrapper = new QueryWrapper<>();
        usernameWrapper.eq("username", registerDTO.getUsername());
        User existingUser = userMapper.selectOne(usernameWrapper);
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已注册
        QueryWrapper<User> phoneWrapper = new QueryWrapper<>();
        phoneWrapper.eq("phone", registerDTO.getPhone());
        User existingPhoneUser = userMapper.selectOne(phoneWrapper);
        if (existingPhoneUser != null) {
            throw new RuntimeException("手机号已注册");
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setRole("member"); // 固定为member角色
        user.setBalance(BigDecimal.ZERO); // 初始余额为0
        user.setPoints(0); // 初始积分为0
        user.setIsDeleted(0);
        
        // 保存用户
        userMapper.insert(user);
        
        // 生成token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        
        // 构建返回结果
        UserInfoDTO userInfoDTO = new UserInfoDTO();
        userInfoDTO.setId(user.getId());
        userInfoDTO.setUsername(user.getUsername());
        userInfoDTO.setRealName(user.getRealName());
        userInfoDTO.setPhone(user.getPhone());
        userInfoDTO.setRole(user.getRole());
        userInfoDTO.setToken(token);
        
        return userInfoDTO;
    }
}