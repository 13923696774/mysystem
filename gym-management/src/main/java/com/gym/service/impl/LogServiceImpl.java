package com.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.PageResult;
import com.gym.dto.OperationLogQueryDTO;
import com.gym.entity.OperationLog;
import com.gym.entity.User;
import com.gym.mapper.OperationLogMapper;
import com.gym.mapper.UserMapper;
import com.gym.service.LogService;
import com.gym.vo.OperationLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LogServiceImpl implements LogService {

    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public void logOperation(Long operatorId, String operationType, String description) {
        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperationType(operationType);
        log.setDescription(description);
        log.setOperationTime(LocalDateTime.now());
        log.setIpAddress(getClientIp());
        log.setUserAgent(getUserAgent());
        operationLogMapper.insert(log);
    }
    
    @Override
    public PageResult<OperationLogVO> getOperationLogs(OperationLogQueryDTO queryDTO) {
        // 构建查询条件
        QueryWrapper<OperationLog> wrapper = new QueryWrapper<>();
        
        if (queryDTO.getUserId() != null) {
            wrapper.eq("operator_id", queryDTO.getUserId());
        }
        if (StringUtils.hasText(queryDTO.getOperationType())) {
            wrapper.eq("operation_type", queryDTO.getOperationType());
        }
        if (queryDTO.getStartDate() != null) {
            wrapper.ge("operation_time", queryDTO.getStartDate());
        }
        if (queryDTO.getEndDate() != null) {
            wrapper.le("operation_time", queryDTO.getEndDate());
        }
        
        wrapper.orderByDesc("operation_time");
        
        // 分页查询
        Page<OperationLog> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        Page<OperationLog> resultPage = operationLogMapper.selectPage(page, wrapper);
        
        // 转换为VO，关联用户信息
        List<OperationLogVO> vos = resultPage.getRecords().stream()
            .map(log -> {
                OperationLogVO vo = new OperationLogVO();
                BeanUtils.copyProperties(log, vo);
                
                // 将operatorId设置为userId
                vo.setUserId(log.getOperatorId());
                
                // 获取用户信息
                User user = userMapper.selectById(log.getOperatorId());
                if (user != null) {
                    vo.setUsername(user.getUsername());
                    vo.setRealName(user.getRealName());
                    vo.setRole(user.getRole());
                }
                
                return vo;
            })
            .collect(Collectors.toList());
        
        return new PageResult<>(resultPage.getTotal(), vos);
    }
    
    private String getClientIp() {
        // 从RequestContextHolder获取HttpServletRequest
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            return ip;
        }
        // 简化实现：返回"127.0.0.1"
        return "127.0.0.1";
    }
    
    private String getUserAgent() {
        // 从RequestContextHolder获取HttpServletRequest
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getHeader("User-Agent");
        }
        // 简化实现
        return "Mozilla/5.0";
    }
}