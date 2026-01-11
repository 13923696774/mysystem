package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.HealthRecordDTO;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.HealthRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/health")
@Tag(name = "健康数据管理", description = "健康数据管理接口")
public class HealthRecordController {
    
    @Autowired
    private HealthRecordService healthRecordService;
    
    @Autowired
    private UserMapper userMapper;
    
    @PostMapping("/record")
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "录入健康数据", description = "员工/管理员为会员录入健康数据")
    public Result addRecord(
            @Validated @RequestBody HealthRecordDTO dto,
            Authentication authentication) {
        Long operatorId = getCurrentUserId(authentication);
        return healthRecordService.addHealthRecord(dto, operatorId);
    }
    
    @GetMapping("/records/{memberId}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取健康记录", description = "获取指定会员的健康记录")
    public Result getRecords(
            @Parameter(description = "会员ID") @PathVariable Long memberId,
            Authentication authentication) {
        Long requestUserId = getCurrentUserId(authentication);
        return healthRecordService.getMemberHealthRecords(memberId, requestUserId);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "获取我的健康记录", description = "会员获取自己的健康记录")
    public Result getMyRecords(Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return healthRecordService.getMemberHealthRecords(memberId, memberId);
    }
    
    @GetMapping("/trend/{memberId}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取健康趋势", description = "获取指定会员的健康趋势数据")
    public Result getTrend(
            @Parameter(description = "会员ID") @PathVariable Long memberId,
            Authentication authentication) {
        Long requestUserId = getCurrentUserId(authentication);
        String currentRole = getCurrentRole(authentication);
        
        // 权限验证：会员只能查看自己的健康趋势
        if ("MEMBER".equals(currentRole) && !memberId.equals(requestUserId)) {
            throw new AccessDeniedException("只能查看自己的健康趋势");
        }
        
        return healthRecordService.getHealthTrend(memberId);
    }
    
    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        User user = userMapper.selectByUsername(username);
        return user != null ? user.getId() : null;
    }
    
    /**
     * 获取当前用户角色
     */
    private String getCurrentRole(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
    }
}