package com.gym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CoachDTO;
import com.gym.entity.Coach;

public interface CoachService {
    
    /**
     * 获取教练列表（分页，可按姓名搜索）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param name 教练姓名（可选）
     * @return 分页教练列表
     */
    Page<Coach> list(int pageNum, int pageSize, String name);
    
    /**
     * 添加教练
     * @param coachDTO 教练信息
     * @return 添加后的教练
     */
    Coach add(CoachDTO coachDTO);
    
    /**
     * 更新教练
     * @param id 教练ID
     * @param coachDTO 教练信息
     * @return 更新后的教练
     */
    Coach update(Long id, CoachDTO coachDTO);
    
    /**
     * 删除教练
     * @param id 教练ID
     * @return 删除结果
     */
    boolean delete(Long id);
}