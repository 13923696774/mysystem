package com.gym.service;

import com.gym.entity.MemberCard;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;

public interface MemberCardService {
    
    /**
     * 会员购买卡
     * @param memberId 会员ID
     * @param cardTypeId 卡类型ID
     * @return 购买的会员卡
     */
    MemberCard buyCard(Long memberId, Long cardTypeId);
    
    /**
     * 获取会员的所有卡
     * @param memberId 会员ID
     * @return 会员卡列表
     */
    List<MemberCard> getMemberCards(Long memberId);
    
    /**
     * 获取卡详情
     * @param cardId 卡ID
     * @return 会员卡详情
     */
    MemberCard getCardDetail(Long cardId);
    
    /**
     * 检查卡是否有效
     * @param cardId 卡ID
     * @return 是否有效
     */
    boolean checkCardValid(Long cardId);
    
    /**
     * 获取所有会员卡（可分页）
     * @param page 页码
     * @param size 每页大小
     * @return 会员卡分页列表
     */
    Page<MemberCard> getAllMemberCards(int page, int size);
}
