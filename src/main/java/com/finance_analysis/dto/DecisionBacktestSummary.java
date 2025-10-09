package com.finance_analysis.dto;

public class DecisionBacktestSummary {

    private String scenarioName;
    private int windowMonths;
    private double medianCumulativeReturn;
    private double bestCumulativeReturn;
    private double worstCumulativeReturn;
    private double hitRate;
    private double annualizedVolatility;
    private double maxDrawdown;
    private String confidenceDescription;
    private DecisionBacktestWindow bestWindow;
    private DecisionBacktestWindow worstWindow;
    private DecisionBacktestWindow medianWindow;

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public int getWindowMonths() {
        return windowMonths;
    }

    public void setWindowMonths(int windowMonths) {
        this.windowMonths = windowMonths;
    }

    public double getMedianCumulativeReturn() {
        return medianCumulativeReturn;
    }

    public void setMedianCumulativeReturn(double medianCumulativeReturn) {
        this.medianCumulativeReturn = medianCumulativeReturn;
    }

    public double getBestCumulativeReturn() {
        return bestCumulativeReturn;
    }

    public void setBestCumulativeReturn(double bestCumulativeReturn) {
        this.bestCumulativeReturn = bestCumulativeReturn;
    }

    public double getWorstCumulativeReturn() {
        return worstCumulativeReturn;
    }

    public void setWorstCumulativeReturn(double worstCumulativeReturn) {
        this.worstCumulativeReturn = worstCumulativeReturn;
    }

    public double getHitRate() {
        return hitRate;
    }

    public void setHitRate(double hitRate) {
        this.hitRate = hitRate;
    }

    public double getAnnualizedVolatility() {
        return annualizedVolatility;
    }

    public void setAnnualizedVolatility(double annualizedVolatility) {
        this.annualizedVolatility = annualizedVolatility;
    }

    public double getMaxDrawdown() {
        return maxDrawdown;
    }

    public void setMaxDrawdown(double maxDrawdown) {
        this.maxDrawdown = maxDrawdown;
    }

    public String getConfidenceDescription() {
        return confidenceDescription;
    }

    public void setConfidenceDescription(String confidenceDescription) {
        this.confidenceDescription = confidenceDescription;
    }

    public DecisionBacktestWindow getBestWindow() {
        return bestWindow;
    }

    public void setBestWindow(DecisionBacktestWindow bestWindow) {
        this.bestWindow = bestWindow;
    }

    public DecisionBacktestWindow getWorstWindow() {
        return worstWindow;
    }

    public void setWorstWindow(DecisionBacktestWindow worstWindow) {
        this.worstWindow = worstWindow;
    }

    public DecisionBacktestWindow getMedianWindow() {
        return medianWindow;
    }

    public void setMedianWindow(DecisionBacktestWindow medianWindow) {
        this.medianWindow = medianWindow;
    }
}
