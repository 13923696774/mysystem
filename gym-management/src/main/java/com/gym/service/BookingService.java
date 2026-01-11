package com.gym.service;

import com.gym.dto.BookingCreateDTO;
import com.gym.common.Result;
import com.gym.entity.Booking;
import java.util.List;

public interface BookingService {
    
    /**
     * 创建预约
     * @param dto 预约信息
     * @param memberId 会员ID
     * @return 预约结果
     */
    Result<String> createBooking(BookingCreateDTO dto, Long memberId);
    
    /**
     * 取消预约
     * @param bookingId 预约ID
     * @param memberId 会员ID
     * @return 取消结果
     */
    Result<String> cancelBooking(Long bookingId, Long memberId);
    
    /**
     * 签到预约
     * @param bookingId 预约ID
     * @param staffId 员工ID
     * @return 签到结果
     */
    Result<String> checkIn(Long bookingId, Long staffId);
    
    /**
     * 获取会员的预约列表
     * @param memberId 会员ID
     * @param status 预约状态（可选）
     * @return 预约列表
     */
    Result<List<Booking>> getMemberBookings(Long memberId, String status);
    
    /**
     * 获取所有预约（员工/管理员）
     * @param status 预约状态（可选）
     * @param date 日期（可选）
     * @return 预约列表
     */
    Result<List<Booking>> getAllBookings(String status, String date);
    
    /**
     * 预约前预检查
     * @param dto 预约信息
     * @param memberId 会员ID
     * @return 预检查结果
     */
    Result<String> preCheckBooking(BookingCreateDTO dto, Long memberId);
}