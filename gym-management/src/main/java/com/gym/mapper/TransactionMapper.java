package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Transaction;
import com.gym.vo.DailyStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
    List<Transaction> selectByMemberId(@Param("memberId") Long memberId);
    
    List<Transaction> selectByDateRange(@Param("startDate") Date startDate, 
                                        @Param("endDate") Date endDate);
    
    BigDecimal sumAmountByTypeAndDate(@Param("type") String type, 
                                      @Param("startDate") Date startDate, 
                                      @Param("endDate") Date endDate);
    
    Integer countByTypeAndDate(@Param("type") String type, 
                               @Param("startDate") Date startDate, 
                               @Param("endDate") Date endDate);
    
    List<DailyStatsVO> selectHourlyStats(@Param("date") Date date);
    
    /**
     * 统计特定会员在特定类型下的交易总金额
     * @param memberId 会员ID
     * @param type 交易类型
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易总金额
     */
    BigDecimal sumMemberAmount(@Param("memberId") Long memberId, 
                              @Param("type") String type, 
                              @Param("startDate") Date startDate, 
                              @Param("endDate") Date endDate);
                              
    @Select("SELECT DATE(create_time) as date, " +
           "SUM(CASE WHEN type = 'RECHARGE' THEN amount ELSE 0 END) as rechargeAmount, " +
           "SUM(CASE WHEN type = 'CONSUME' THEN amount ELSE 0 END) as consumeAmount " +
           "FROM transactions " +
           "WHERE create_time >= #{startDate} AND create_time <= #{endDate} " +
           "GROUP BY DATE(create_time)")
    List<Map<String, Object>> selectIncomeTrend(@Param("startDate") Date startDate, 
                                              @Param("endDate") Date endDate);
    
    @Select("SELECT SUM(amount) FROM transactions WHERE DATE(create_time) = CURRENT_DATE")
    BigDecimal sumIncomeToday();
}