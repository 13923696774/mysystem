package com.gym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.ScheduleDTO;
import com.gym.entity.Schedule;
import java.time.LocalDate;

public interface ScheduleService {
    
    /**
     * 获取排班列表（分页，可按日期筛选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param date 日期筛选（可选）
     * @return 分页排班列表
     */
    Page<Schedule> list(int pageNum, int pageSize, LocalDate date);
    
    /**
     * 添加排班
     * @param scheduleDTO 排班信息
     * @return 添加后的排班
     */
    Schedule add(ScheduleDTO scheduleDTO);
    
    /**
     * 更新排班
     * @param id 排班ID
     * @param scheduleDTO 排班信息
     * @return 更新后的排班
     */
    Schedule update(Long id, ScheduleDTO scheduleDTO);
    
    /**
     * 删除排班
     * @param id 排班ID
     * @return 删除结果
     */
    boolean delete(Long id);
    
    /**
     * 会员查看可预约的排班（分页，可按日期筛选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param date 日期筛选（可选）
     * @return 分页排班列表
     */
    Page<Schedule> memberList(int pageNum, int pageSize, LocalDate date);
}