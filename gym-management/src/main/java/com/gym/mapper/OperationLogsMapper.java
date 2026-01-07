package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.OperationLogs;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogsMapper extends BaseMapper<OperationLogs> {
}