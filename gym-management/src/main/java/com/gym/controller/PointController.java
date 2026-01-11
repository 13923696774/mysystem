package com.gym.controller;

import com.gym.common.Result;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.PointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/points")
@Tag(name = "积分管理", description = "积分管理接口")
public class PointController {
    
    @Autowired
    private PointService pointService;
    
    @Autowired
    private UserMapper userMapper;
    
    @PostMapping("/signin")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "会员签到", description = "会员签到获取积分")
    public Result signIn(Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return pointService.signIn(memberId);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "获取我的积分信息", description = "会员获取自己的积分信息和积分明细")
    public Result getMyPoints(Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return pointService.getMemberPoints(memberId);
    }
    
    @GetMapping("/total")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "获取我的总积分", description = "会员获取自己的总积分")
    public Result getTotalPoints(Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        User member = userMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        return Result.success(member.getPoints());
    }
    
    @PostMapping("/exchange/{giftId}")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "积分兑换礼品", description = "会员使用积分兑换礼品")
    public Result exchangeGift(
            @Parameter(description = "礼品ID") @PathVariable Long giftId,
            Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return pointService.exchangeGift(memberId, giftId);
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
}