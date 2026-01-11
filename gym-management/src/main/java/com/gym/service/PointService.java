package com.gym.service;

import com.gym.common.Result;

public interface PointService {
    /**
     * 会员签到获取积分
     * @param memberId 会员ID
     * @return 统一返回结果
     */
    Result signIn(Long memberId);
    
    /**
     * 获取会员积分信息
     * @param memberId 会员ID
     * @return 统一返回结果
     */
    Result getMemberPoints(Long memberId);
    
    /**
     * 积分兑换礼品
     * @param memberId 会员ID
     * @param giftId 礼品ID
     * @return 统一返回结果
     */
    Result exchangeGift(Long memberId, Long giftId);
}