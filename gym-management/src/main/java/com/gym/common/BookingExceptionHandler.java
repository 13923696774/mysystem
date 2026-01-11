package com.gym.common;

import com.gym.exception.BookingFullException;
import com.gym.exception.CardInvalidException;
import com.gym.exception.CourseStartedException;
import com.gym.exception.DuplicateBookingException;
import com.gym.exception.TimeConflictException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class BookingExceptionHandler {
    @ExceptionHandler(BookingFullException.class)
    public Result<String> handleBookingFull(BookingFullException e) {
        return Result.error(400, "课程已满，请选择其他时段");
    }
    
    @ExceptionHandler(DuplicateBookingException.class)
    public Result<String> handleDuplicate(DuplicateBookingException e) {
        return Result.error(400, "已预约该课程，请勿重复预约");
    }
    
    @ExceptionHandler(TimeConflictException.class)
    public Result<String> handleTimeConflict(TimeConflictException e) {
        return Result.error(400, "预约时间冲突，请选择其他时间");
    }
    
    @ExceptionHandler(CardInvalidException.class)
    public Result<String> handleCardInvalid(CardInvalidException e) {
        return Result.error(400, e.getMessage());
    }
    
    @ExceptionHandler(CourseStartedException.class)
    public Result<String> handleCourseStarted(CourseStartedException e) {
        return Result.error(400, "课程已开始，无法预约");
    }
}