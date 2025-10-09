package com.finance_analysis.dto;

public class DecisionBacktestWindow {

    private String windowPeriod;
    private double cumulativeReturn;
    private double annualizedReturn;

    public DecisionBacktestWindow() {
    }

    public DecisionBacktestWindow(String windowPeriod, double cumulativeReturn, double annualizedReturn) {
        this.windowPeriod = windowPeriod;
        this.cumulativeReturn = cumulativeReturn;
        this.annualizedReturn = annualizedReturn;
    }

    public String getWindowPeriod() {
        return windowPeriod;
    }

    public void setWindowPeriod(String windowPeriod) {
        this.windowPeriod = windowPeriod;
    }

    public double getCumulativeReturn() {
        return cumulativeReturn;
    }

    public void setCumulativeReturn(double cumulativeReturn) {
        this.cumulativeReturn = cumulativeReturn;
    }

    public double getAnnualizedReturn() {
        return annualizedReturn;
    }

    public void setAnnualizedReturn(double annualizedReturn) {
        this.annualizedReturn = annualizedReturn;
    }
}
