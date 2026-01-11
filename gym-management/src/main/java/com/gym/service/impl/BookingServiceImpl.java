package com.gym.service.impl;

import com.gym.common.Result;
import com.gym.dto.BookingCreateDTO;
import com.gym.entity.Booking;
import com.gym.entity.MemberCard;
import com.gym.entity.Schedule;
import com.gym.exception.BookingFullException;
import com.gym.exception.BusinessException;
import com.gym.exception.CardInvalidException;
import com.gym.exception.CourseStartedException;
import com.gym.exception.DuplicateBookingException;
import com.gym.exception.TimeConflictException;
import com.gym.mapper.BookingMapper;
import com.gym.mapper.ScheduleMapper;
import com.gym.service.BookingService;
import com.gym.service.LogService;
import com.gym.service.MemberCardService;
import com.gym.service.PointService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);
    
    @Autowired
    private BookingMapper bookingMapper;
    
    @Autowired
    private ScheduleMapper scheduleMapper;
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private LogService logService;
    
    @Autowired
    private PointService pointService;
    
    @Override
    public Result<String> preCheckBooking(BookingCreateDTO dto, Long memberId) {
        logger.info("预约前预检查，会员ID: {}, 排班ID: {}, 会员卡ID: {}", memberId, dto.getScheduleId(), dto.getCardUsedId());
        
        // 1. 获取排班信息
        Schedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        if (schedule == null) {
            return Result.error("排班不存在");
        }
        
        // 2. 检查排班是否已开始
        if (schedule.getStartTime().isBefore(LocalDateTime.now())) {
            throw new CourseStartedException("课程已开始，无法预约");
        }
        
        // 3. 检查课程是否已满
        if (schedule.getBookedCount() >= schedule.getMaxCapacity()) {
            throw new BookingFullException("课程已满，无法预约");
        }
        
        // 4. 检查会员卡有效性
        validateMemberCard(dto.getCardUsedId(), memberId);
        
        // 5. 检查是否已预约该课程
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Booking> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("member_id", memberId);
        queryWrapper.eq("schedule_id", dto.getScheduleId());
        queryWrapper.eq("status", "booked");
        Booking existingBooking = bookingMapper.selectOne(queryWrapper);
        if (existingBooking != null) {
            throw new DuplicateBookingException("已预约该课程，请勿重复预约");
        }
        
        // 6. 检查时间冲突（当前时段是否有其他预约）
        // 获取当前排班的时间段
        LocalDateTime start = schedule.getStartTime();
        LocalDateTime end = schedule.getEndTime();
        
        // 查询会员在同一时间段的其他预约
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Booking> conflictQuery = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        conflictQuery.eq("member_id", memberId);
        conflictQuery.eq("status", "booked");
        conflictQuery.ne("schedule_id", dto.getScheduleId());
        conflictQuery.apply("schedule_id IN (SELECT id FROM schedule WHERE (start_time < {0} AND end_time > {1}))", end, start);
        
        List<Booking> conflictingBookings = bookingMapper.selectList(conflictQuery);
        if (!conflictingBookings.isEmpty()) {
            throw new TimeConflictException("该时间段已有其他预约，请选择其他时间");
        }
        
        logger.info("预约前预检查通过，会员ID: {}, 排班ID: {}", memberId, dto.getScheduleId());
        return Result.success("预检查通过，可以预约");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createBooking(BookingCreateDTO dto, Long memberId) {
        logger.info("创建预约，会员ID: {}, 排班ID: {}, 会员卡ID: {}", memberId, dto.getScheduleId(), dto.getCardUsedId());
        
        // 1. 先执行预检查
        preCheckBooking(dto, memberId);
        
        // 2. 获取排班信息和会员卡
        Schedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        MemberCard card = validateMemberCard(dto.getCardUsedId(), memberId);
        
        // 3. 插入预约记录
        Booking booking = new Booking();
        booking.setMemberId(memberId);
        booking.setScheduleId(dto.getScheduleId());
        booking.setCardUsedId(card.getId());
        booking.setStatus("booked");
        booking.setBookTime(LocalDateTime.now());
        bookingMapper.insert(booking);
        
        // 4. 更新排班已预约数，使用条件更新防止超售
        int updated = scheduleMapper.updateBookedCount(
            schedule.getId(), schedule.getBookedCount());
        
        if (updated == 0) {
            // 更新失败，说明已满或版本冲突，回滚事务
            throw new BookingFullException("课程已满，预约失败");
        }
        
        logger.info("预约成功，预约ID: {}", booking.getId());
        return Result.success("预约成功");
    }
    
    /**
     * 验证会员卡有效性
     * @param cardId 会员卡ID
     * @param memberId 会员ID
     * @return 有效的会员卡
     */
    private MemberCard validateMemberCard(Long cardId, Long memberId) {
        MemberCard card = memberCardService.getCardDetail(cardId);
        
        // 检查卡是否存在
        if (card == null) {
            throw new CardInvalidException("会员卡不存在");
        }
        
        // 检查卡是否属于当前会员
        if (!card.getMemberId().equals(memberId)) {
            throw new CardInvalidException("会员卡不属于当前会员");
        }
        
        // 检查卡是否有效
        if (!memberCardService.checkCardValid(cardId)) {
            throw new CardInvalidException("会员卡无效");
        }
        
        return card;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> cancelBooking(Long bookingId, Long memberId) {
        logger.info("取消预约，预约ID: {}, 会员ID: {}", bookingId, memberId);
        
        // 1. 查询预约记录
        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null || !booking.getMemberId().equals(memberId)) {
            logger.error("预约不存在或无权操作，预约ID: {}, 会员ID: {}", bookingId, memberId);
            return Result.error("预约不存在或无权操作");
        }
        
        // 2. 只能取消状态为booked的预约
        if (!"booked".equals(booking.getStatus())) {
            logger.error("只能取消未开始的预约，预约ID: {}, 当前状态: {}", bookingId, booking.getStatus());
            return Result.error("只能取消未开始的预约");
        }
        
        // 3. 检查是否超过可取消时间（提前2小时）
        Schedule schedule = scheduleMapper.selectById(booking.getScheduleId());
        if (schedule.getStartTime().minusHours(2).isBefore(LocalDateTime.now())) {
            logger.error("距离课程开始不足2小时，无法取消，预约ID: {}, 课程开始时间: {}", bookingId, schedule.getStartTime());
            return Result.error("距离课程开始不足2小时，无法取消");
        }
        
        // 4. 更新预约状态
        booking.setStatus("canceled");
        bookingMapper.updateById(booking);
        
        // 5. 减少排班已预约数
        scheduleMapper.decreaseBookedCount(booking.getScheduleId());
        
        logger.info("取消预约成功，预约ID: {}", bookingId);
        return Result.success("取消成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> checkIn(Long bookingId, Long staffId) {
        logger.info("签到预约，预约ID: {}, 员工ID: {}", bookingId, staffId);
        
        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            logger.error("预约不存在，预约ID: {}", bookingId);
            return Result.error("预约不存在");
        }
        
        if (!"booked".equals(booking.getStatus())) {
            logger.error("只能签到达状态为booked的预约，预约ID: {}, 当前状态: {}", bookingId, booking.getStatus());
            return Result.error("只能签到达状态为booked的预约");
        }
        
        // 更新状态和签到时间
        booking.setStatus("checked_in");
        booking.setCheckinTime(LocalDateTime.now());
        bookingMapper.updateById(booking);
        
        // 记录操作日志
        logService.logOperation(staffId, "checkin", "签到预约ID: " + bookingId);
        
        // 签到成功后，给会员加积分（如果今天还没签到过）
        try {
            pointService.signIn(booking.getMemberId());
        } catch (BusinessException e) {
            // 如果已经签到过，忽略异常，继续执行
            logger.info("会员{}今天已签到，不再重复获得积分", booking.getMemberId());
        }
        
        logger.info("签到成功，预约ID: {}", bookingId);
        return Result.success("签到成功");
    }

    @Override
    public Result<List<Booking>> getMemberBookings(Long memberId, String status) {
        logger.info("获取会员预约，会员ID: {}, 状态: {}", memberId, status);
        
        // 使用QueryWrapper构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Booking> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("member_id", memberId);
        
        // 如果有状态参数，则添加状态条件
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        // 按预约时间倒序排序
        queryWrapper.orderByDesc("book_time");
        
        // 查询预约列表
        List<Booking> bookings = bookingMapper.selectList(queryWrapper);
        
        logger.info("获取会员预约成功，会员ID: {}, 数量: {}", memberId, bookings.size());
        return Result.success(bookings);
    }

    @Override
    public Result<List<Booking>> getAllBookings(String status, String date) {
        logger.info("获取所有预约，状态: {}, 日期: {}", status, date);
        
        // 使用QueryWrapper构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Booking> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        // 如果有状态参数，则添加状态条件
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        // 如果有日期参数，则添加日期条件
        if (date != null && !date.isEmpty()) {
            try {
                // 将日期字符串转换为LocalDate
                LocalDate queryDate = LocalDate.parse(date);
                // 查询当天的预约
                queryWrapper.apply("DATE(book_time) = {0}", queryDate);
            } catch (Exception e) {
                logger.error("日期格式错误: {}", date, e);
                return Result.error("日期格式错误，应为yyyy-MM-dd");
            }
        }
        
        // 按预约时间倒序排序
        queryWrapper.orderByDesc("book_time");
        
        // 查询预约列表
        List<Booking> bookings = bookingMapper.selectList(queryWrapper);
        
        logger.info("获取所有预约成功，数量: {}", bookings.size());
        return Result.success(bookings);
    }
}