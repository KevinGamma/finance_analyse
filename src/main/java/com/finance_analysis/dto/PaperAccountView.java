package com.finance_analysis.dto;

import java.math.BigDecimal;

public class PaperAccountView {

    private BigDecimal cashBalance;
    private BigDecimal realizedPnl;
    private BigDecimal totalMarketValue;
    private BigDecimal totalEquity;
    private BigDecimal cumulativePnl;

    public BigDecimal getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(BigDecimal cashBalance) {
        this.cashBalance = cashBalance;
    }

    public BigDecimal getRealizedPnl() {
        return realizedPnl;
    }

    public void setRealizedPnl(BigDecimal realizedPnl) {
        this.realizedPnl = realizedPnl;
    }

    public BigDecimal getTotalMarketValue() {
        return totalMarketValue;
    }

    public void setTotalMarketValue(BigDecimal totalMarketValue) {
        this.totalMarketValue = totalMarketValue;
    }

    public BigDecimal getTotalEquity() {
        return totalEquity;
    }

    public void setTotalEquity(BigDecimal totalEquity) {
        this.totalEquity = totalEquity;
    }

    public BigDecimal getCumulativePnl() {
        return cumulativePnl;
    }

    public void setCumulativePnl(BigDecimal cumulativePnl) {
        this.cumulativePnl = cumulativePnl;
    }
}
