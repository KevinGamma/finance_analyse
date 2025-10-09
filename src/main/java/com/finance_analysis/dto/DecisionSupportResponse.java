package com.finance_analysis.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.finance_analysis.dto.DecisionSupportRequest.DecisionMode;
import com.finance_analysis.dto.StrategyGameState;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DecisionSupportResponse {

    private Long id;
    private String companyCode;
    private DecisionMode decisionMode;
    private String scenarioKey;
    private String scenarioName;
    private String scenarioNarrative;
    private String llmNarrative;
    private List<String> recommendedActions;
    private List<String> risksToMonitor;
    private List<IndicatorImpactRange> indicatorImpacts;
    private DecisionBacktestSummary backtestSummary;
    private StrategyGameState gameState;
    private LocalDateTime evaluatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public DecisionMode getDecisionMode() {
        return decisionMode;
    }

    public void setDecisionMode(DecisionMode decisionMode) {
        this.decisionMode = decisionMode;
    }

    public String getScenarioKey() {
        return scenarioKey;
    }

    public void setScenarioKey(String scenarioKey) {
        this.scenarioKey = scenarioKey;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public String getScenarioNarrative() {
        return scenarioNarrative;
    }

    public void setScenarioNarrative(String scenarioNarrative) {
        this.scenarioNarrative = scenarioNarrative;
    }

    public String getLlmNarrative() {
        return llmNarrative;
    }

    public void setLlmNarrative(String llmNarrative) {
        this.llmNarrative = llmNarrative;
    }

    public List<String> getRecommendedActions() {
        return recommendedActions;
    }

    public void setRecommendedActions(List<String> recommendedActions) {
        this.recommendedActions = recommendedActions;
    }

    public List<String> getRisksToMonitor() {
        return risksToMonitor;
    }

    public void setRisksToMonitor(List<String> risksToMonitor) {
        this.risksToMonitor = risksToMonitor;
    }

    public List<IndicatorImpactRange> getIndicatorImpacts() {
        return indicatorImpacts;
    }

    public void setIndicatorImpacts(List<IndicatorImpactRange> indicatorImpacts) {
        this.indicatorImpacts = indicatorImpacts;
    }

    public DecisionBacktestSummary getBacktestSummary() {
        return backtestSummary;
    }

    public void setBacktestSummary(DecisionBacktestSummary backtestSummary) {
        this.backtestSummary = backtestSummary;
    }

    public StrategyGameState getGameState() {
        return gameState;
    }

    public void setGameState(StrategyGameState gameState) {
        this.gameState = gameState;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
