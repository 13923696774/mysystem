package com.gym.vo;

import java.util.List;

public class MemberGrowthStatsVO {
    private String startDate;
    private String endDate;
    private List<MemberGrowthVO> dailyStats;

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

    public List<MemberGrowthVO> getDailyStats() {
        return dailyStats;
    }

    public void setDailyStats(List<MemberGrowthVO> dailyStats) {
        this.dailyStats = dailyStats;
    }
}