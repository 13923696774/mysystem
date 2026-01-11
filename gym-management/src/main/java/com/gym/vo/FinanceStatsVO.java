package com.gym.vo;

import java.math.BigDecimal;
import java.util.Date;

public class FinanceStatsVO {
    private BigDecimal rechargeTotal;
    private BigDecimal consumeTotal;
    private BigDecimal refundTotal;
    private BigDecimal netIncome;
    private Integer rechargeCount;
    private Integer consumeCount;
    private Date startDate;
    private Date endDate;

    public BigDecimal getRechargeTotal() {
        return rechargeTotal;
    }

    public void setRechargeTotal(BigDecimal rechargeTotal) {
        this.rechargeTotal = rechargeTotal;
    }

    public BigDecimal getConsumeTotal() {
        return consumeTotal;
    }

    public void setConsumeTotal(BigDecimal consumeTotal) {
        this.consumeTotal = consumeTotal;
    }

    public BigDecimal getRefundTotal() {
        return refundTotal;
    }

    public void setRefundTotal(BigDecimal refundTotal) {
        this.refundTotal = refundTotal;
    }

    public BigDecimal getNetIncome() {
        return netIncome;
    }

    public void setNetIncome(BigDecimal netIncome) {
        this.netIncome = netIncome;
    }

    public Integer getRechargeCount() {
        return rechargeCount;
    }

    public void setRechargeCount(Integer rechargeCount) {
        this.rechargeCount = rechargeCount;
    }

    public Integer getConsumeCount() {
        return consumeCount;
    }

    public void setConsumeCount(Integer consumeCount) {
        this.consumeCount = consumeCount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}