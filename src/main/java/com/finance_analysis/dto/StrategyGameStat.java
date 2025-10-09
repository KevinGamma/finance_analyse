package com.finance_analysis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StrategyGameStat {

    private String name;
    private String mood;
    private String currentValue;
    private String projectedRange;
    private int momentum;

    public StrategyGameStat() {
    }

    public StrategyGameStat(String name, String mood, String currentValue, String projectedRange, int momentum) {
        this.name = name;
        this.mood = mood;
        this.currentValue = currentValue;
        this.projectedRange = projectedRange;
        this.momentum = momentum;
    }

    public static StrategyGameStat of(String name, String mood, String currentValue, String projectedRange, int momentum) {
        return new StrategyGameStat(name, mood, currentValue, projectedRange, momentum);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public String getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(String currentValue) {
        this.currentValue = currentValue;
    }

    public String getProjectedRange() {
        return projectedRange;
    }

    public void setProjectedRange(String projectedRange) {
        this.projectedRange = projectedRange;
    }

    public int getMomentum() {
        return momentum;
    }

    public void setMomentum(int momentum) {
        this.momentum = momentum;
    }
}
