package com.gym.controller;

import com.gym.dto.BookingCreateDTO;
import com.gym.common.Result;
import com.gym.entity.Booking;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "预约管理", description = "预约管理接口")
public class BookingController {
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private UserMapper userMapper;
    
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "创建预约", description = "会员创建新预约")
    public Result<String> createBooking(
            @Validated @RequestBody BookingCreateDTO dto,
            Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return bookingService.createBooking(dto, memberId);
    }
    
    @PostMapping("/pre-check")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "预约前预检查", description = "会员在预约前进行冲突检查")
    public Result<String> preCheckBooking(
            @Validated @RequestBody BookingCreateDTO dto,
            Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return bookingService.preCheckBooking(dto, memberId);
    }
    
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "取消预约", description = "会员取消自己的预约")
    public Result<String> cancelBooking(
            @Parameter(description = "预约ID") @PathVariable Long id,
            Authentication authentication) {
        Long memberId = getCurrentUserId(authentication);
        return bookingService.cancelBooking(id, memberId);
    }
    
    @PutMapping("/{id}/checkin")
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "签到", description = "员工或管理员为会员签到")
    public Result<String> checkIn(
            @Parameter(description = "预约ID") @PathVariable Long id,
            Authentication authentication) {
        Long staffId = getCurrentUserId(authentication);
        return bookingService.checkIn(id, staffId);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_MEMBER')")
    @Operation(summary = "获取我的预约", description = "会员获取自己的预约列表")
    public Result<List<Booking>> getMyBookings(
            Authentication authentication,
            @Parameter(description = "预约状态（可选）") @RequestParam(required = false) String status) {
        Long memberId = getCurrentUserId(authentication);
        return bookingService.getMemberBookings(memberId, status);
    }
    
    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取所有预约", description = "员工或管理员获取所有预约列表")
    public Result<List<Booking>> getAllBookings(
            @Parameter(description = "预约状态（可选）") @RequestParam(required = false) String status,
            @Parameter(description = "日期（可选）") @RequestParam(required = false) String date) {
        return bookingService.getAllBookings(status, date);
    }
    
    private Long getCurrentUserId(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        User user = userMapper.selectByUsername(username);
        return user != null ? user.getId() : null;
    }
}