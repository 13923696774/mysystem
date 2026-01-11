package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.OperationLogQueryDTO;
import com.gym.mapper.OperationLogMapper;
import com.gym.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class OperationLogController {
    
    @Autowired
    private LogService operationLogService;
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @GetMapping("/operation")
    @PreAuthorize("hasRole('ADMIN')")  // 只有管理员可以查看操作日志
    public Result getOperationLogs(OperationLogQueryDTO queryDTO) {
        return Result.success(operationLogService.getOperationLogs(queryDTO));
    }
    
    @GetMapping("/operation/types")
    @PreAuthorize("hasRole('ADMIN')")
    public Result getOperationTypes() {
        // 返回系统中已有的操作类型
        List<String> types = operationLogMapper.selectDistinctOperationTypes();
        return Result.success(types);
    }
    
    @DeleteMapping("/operation/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result deleteLog(@PathVariable Long id) {
        operationLogMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
