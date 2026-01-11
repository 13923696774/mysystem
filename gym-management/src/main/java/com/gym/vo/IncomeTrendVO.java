package com.gym.vo;

import java.util.List;

public class IncomeTrendVO {
    private String startDate;
    private String endDate;
    private List<IncomeStatsVO> dailyStats;

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public List<IncomeStatsVO> getDailyStats() {
        return dailyStats;
    }

    public void setDailyStats(List<IncomeStatsVO> dailyStats) {
        this.dailyStats = dailyStats;
    }
}