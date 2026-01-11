package com.gym.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志查询参数DTO
 */
@Data
public class OperationLogQueryDTO {
    /**
     * 操作人ID
     */
    private Long userId;
    
    /**
     * 操作类型
     */
    private String operationType;
    
    /**
     * 开始日期
     */
    private LocalDateTime startDate;
    
    /**
     * 结束日期
     */
    private LocalDateTime endDate;
    
    /**
     * 当前页码
     */
    private Long page = 1L;
    
    /**
     * 每页大小
     */
    private Long size = 10L;
}
