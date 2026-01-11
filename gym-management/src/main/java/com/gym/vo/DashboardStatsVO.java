package com.gym.vo;

import java.math.BigDecimal;

public class DashboardStatsVO {
    private int newMembersToday;
    private int bookingsToday;
    private BigDecimal incomeToday;
    private int checkinsToday;

    public int getNewMembersToday() {
        return newMembersToday;
    }

    public void setNewMembersToday(int newMembersToday) {
        this.newMembersToday = newMembersToday;
    }

    public int getBookingsToday() {
        return bookingsToday;
    }

    public void setBookingsToday(int bookingsToday) {
        this.bookingsToday = bookingsToday;
    }

    public BigDecimal getIncomeToday() {
        return incomeToday;
    }

    public void setIncomeToday(BigDecimal incomeToday) {
        this.incomeToday = incomeToday;
    }

    public int getCheckinsToday() {
        return checkinsToday;
    }

    public void setCheckinsToday(int checkinsToday) {
        this.checkinsToday = checkinsToday;
    }
}