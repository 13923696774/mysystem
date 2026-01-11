package com.gym.vo;

import java.util.List;

public class CourseHeatStatsVO {
    private String startDate;
    private String endDate;
    private List<CourseHeatVO> courseStats;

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

    public List<CourseHeatVO> getCourseStats() {
        return courseStats;
    }

    public void setCourseStats(List<CourseHeatVO> courseStats) {
        this.courseStats = courseStats;
    }
}