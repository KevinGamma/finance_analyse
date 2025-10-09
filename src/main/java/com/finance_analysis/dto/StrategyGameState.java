package com.finance_analysis.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StrategyGameState {

    private String turnTitle;
    private String situationSummary;
    private String gmTip;
    private String momentumSummary;
    private List<StrategyGameStat> stats;
    private List<StrategyGameChoice> choices;

    public String getTurnTitle() {
        return turnTitle;
    }

    public void setTurnTitle(String turnTitle) {
        this.turnTitle = turnTitle;
    }

    public String getSituationSummary() {
        return situationSummary;
    }

    public void setSituationSummary(String situationSummary) {
        this.situationSummary = situationSummary;
    }

    public String getGmTip() {
        return gmTip;
    }

    public void setGmTip(String gmTip) {
        this.gmTip = gmTip;
    }

    public String getMomentumSummary() {
        return momentumSummary;
    }

    public void setMomentumSummary(String momentumSummary) {
        this.momentumSummary = momentumSummary;
    }

    public List<StrategyGameStat> getStats() {
        return stats;
    }

    public void setStats(List<StrategyGameStat> stats) {
        this.stats = stats;
    }

    public List<StrategyGameChoice> getChoices() {
        return choices;
    }

    public void setChoices(List<StrategyGameChoice> choices) {
        this.choices = choices;
    }
}
