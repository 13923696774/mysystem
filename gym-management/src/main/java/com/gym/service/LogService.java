package com.gym.service;

import com.gym.common.PageResult;
import com.gym.dto.OperationLogQueryDTO;
import com.gym.vo.OperationLogVO;

public interface LogService {
    /**
     * 记录操作日志
     * @param operatorId 操作人ID
     * @param operationType 操作类型
     * @param description 操作描述
     */
    void logOperation(Long operatorId, String operationType, String description);
    
    /**
     * 查询操作日志
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<OperationLogVO> getOperationLogs(OperationLogQueryDTO queryDTO);
}