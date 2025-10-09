package com.finance_analysis.dto;

import java.util.Collections;
import java.util.List;

public class DeepSeekDecisionResult {

    private String narrative;
    private List<String> recommendedActions;
    private List<String> risksToMonitor;

    public DeepSeekDecisionResult() {
        this.recommendedActions = Collections.emptyList();
        this.risksToMonitor = Collections.emptyList();
    }

    public String getNarrative() {
        return narrative;
    }

    public void setNarrative(String narrative) {
        this.narrative = narrative;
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
}
