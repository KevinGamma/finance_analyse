package com.finance_analysis.dto;

public class IndicatorImpactRange {

    private String indicator;
    private String sentiment;
    private double baseline;
    private double expectedMin;
    private double expectedMax;
    private String units;

    public IndicatorImpactRange() {
    }

    public IndicatorImpactRange(String indicator, String sentiment, double baseline, double expectedMin, double expectedMax, String units) {
        this.indicator = indicator;
        this.sentiment = sentiment;
        this.baseline = baseline;
        this.expectedMin = expectedMin;
        this.expectedMax = expectedMax;
        this.units = units;
    }

    public String getIndicator() {
        return indicator;
    }

    public void setIndicator(String indicator) {
        this.indicator = indicator;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public double getBaseline() {
        return baseline;
    }

    public void setBaseline(double baseline) {
        this.baseline = baseline;
    }

    public double getExpectedMin() {
        return expectedMin;
    }

    public void setExpectedMin(double expectedMin) {
        this.expectedMin = expectedMin;
    }

    public double getExpectedMax() {
        return expectedMax;
    }

    public void setExpectedMax(double expectedMax) {
        this.expectedMax = expectedMax;
    }

    public String getUnits() {
        return units;
    }

    public void setUnits(String units) {
        this.units = units;
    }
}
