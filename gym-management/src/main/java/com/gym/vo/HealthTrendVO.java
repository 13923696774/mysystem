package com.gym.vo;

import com.gym.entity.HealthRecord;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class HealthTrendVO {
    
    private List<LocalDate> dates;
    private List<BigDecimal> weights;
    private List<BigDecimal> bodyFats;
    
    public HealthTrendVO() {
        this.dates = new ArrayList<>();
        this.weights = new ArrayList<>();
        this.bodyFats = new ArrayList<>();
    }
    
    /**
     * 从健康记录列表创建健康趋势VO
     * @param records 健康记录列表
     * @return 健康趋势VO
     */
    public static HealthTrendVO fromRecords(List<HealthRecord> records) {
        HealthTrendVO vo = new HealthTrendVO();
        
        if (records != null && !records.isEmpty()) {
            for (HealthRecord record : records) {
                vo.getDates().add(record.getRecordDate());
                vo.getWeights().add(record.getWeight());
                vo.getBodyFats().add(record.getBodyFat());
            }
        }
        
        return vo;
    }
}