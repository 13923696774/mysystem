package com.gym.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
public class ScheduleDTO {
    
    @NotNull(message = "课程ID不能为空")
    private Long courseId;
    
    @NotNull(message = "教练ID不能为空")
    private Long coachId;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    @Positive(message = "最大容量必须大于0")
    private Integer maxCapacity;

    public Long getCourseId() {
        return courseId;
    }

    public Long getCoachId() {
        return coachId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }
}