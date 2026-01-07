package com.gym.service;

import com.gym.dto.CardTypeDTO;
import com.gym.entity.CardType;

import java.util.List;

public interface CardTypeService {
    
    /**
     * 获取所有卡类型
     * @return 卡类型列表
     */
    List<CardType> listAll();
    
    /**
     * 添加卡类型
     * @param cardTypeDTO 卡类型信息
     * @return 添加后的卡类型
     */
    CardType add(CardTypeDTO cardTypeDTO);
    
    /**
     * 更新卡类型
     * @param id 卡类型ID
     * @param cardTypeDTO 卡类型信息
     * @return 更新后的卡类型
     */
    CardType update(Long id, CardTypeDTO cardTypeDTO);
    
    /**
     * 删除卡类型
     * @param id 卡类型ID
     * @return 删除结果
     */
    boolean delete(Long id);
}