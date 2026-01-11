package com.gym.service;

import com.gym.common.Result;
import com.gym.dto.HealthRecordDTO;
import com.gym.entity.HealthRecord;

import java.util.List;

public interface HealthRecordService {
    /**
     * 员工录入健康记录
     * @param dto 健康记录DTO
     * @param operatorId 操作人ID
     * @return 统一返回结果
     */
    Result addHealthRecord(HealthRecordDTO dto, Long operatorId);
    
    /**
     * 获取会员健康记录
     * @param memberId 会员ID
     * @param requestUserId 请求用户ID
     * @return 统一返回结果
     */
    Result getMemberHealthRecords(Long memberId, Long requestUserId);
    
    /**
     * 获取健康趋势
     * @param memberId 会员ID
     * @return 统一返回结果
     */
    Result getHealthTrend(Long memberId);
}