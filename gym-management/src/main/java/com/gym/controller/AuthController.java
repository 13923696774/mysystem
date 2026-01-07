package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gym.common.Result;
import com.gym.dto.LoginDTO;
import com.gym.dto.RegisterDTO;
import com.gym.dto.UserInfoDTO;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.security.JwtUtil;
import com.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private UserMapper userMapper;
    
    // 登录接口
    @PostMapping("/login")
    public Result<UserInfoDTO> login(@Validated @RequestBody LoginDTO loginDTO) {
        System.out.println("接收到登录请求: " + loginDTO.getUsername() + ", 密码: " + loginDTO.getPassword());
        
        try {
            // 执行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
            );
            System.out.println("认证成功: " + authentication);
            
            // 设置认证信息到SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // 获取用户信息
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            String role = userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
            
            // 从数据库获取完整用户信息
            System.out.println("开始查询完整用户信息: " + username);
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.eq("username", username);
            User user = userMapper.selectOne(wrapper);
            System.out.println("查询到用户信息: " + user);
            
            // 生成token
            String token = jwtUtil.generateToken(username, role);
            System.out.println("生成token: " + token);
            
            // 构建返回结果
            UserInfoDTO userInfoDTO = new UserInfoDTO();
            if (user != null) {
                userInfoDTO.setId(user.getId());
                userInfoDTO.setUsername(user.getUsername());
                userInfoDTO.setRealName(user.getRealName());
                userInfoDTO.setPhone(user.getPhone());
                System.out.println("构建用户信息DTO成功，用户ID: " + user.getId());
            } else {
                userInfoDTO.setUsername(username);
                userInfoDTO.setRealName("");
                userInfoDTO.setPhone("");
                System.out.println("构建用户信息DTO成功，但未找到用户完整信息");
            }
            userInfoDTO.setRole(role);
            userInfoDTO.setToken(token);
            
            return Result.success(userInfoDTO);
        } catch (Exception e) {
            System.out.println("登录过程异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error(500, "登录失败: " + e.getMessage());
        }
    }
    
    @Autowired
    private AuthService authService;
    
    // 注册接口
    @PostMapping("/register")
    public Result<UserInfoDTO> register(@Validated @RequestBody RegisterDTO registerDTO) {
        UserInfoDTO userInfoDTO = authService.register(registerDTO);
        return Result.success(userInfoDTO);
    }
}