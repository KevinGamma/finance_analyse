package com.finance_analysis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StrategyGameChoice {

    private String id;
    private String label;
    private String description;
    private String tone;
    private String consequence;

    public StrategyGameChoice() {
    }

    public StrategyGameChoice(String id, String label, String description, String tone, String consequence) {
        this.id = id;
        this.label = label;
        this.description = description;
        this.tone = tone;
        this.consequence = consequence;
    }

    public static StrategyGameChoice of(String id, String label, String description, String tone, String consequence) {
        return new StrategyGameChoice(id, label, description, tone, consequence);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTone() {
        return tone;
    }

    public void setTone(String tone) {
        this.tone = tone;
    }

    public String getConsequence() {
        return consequence;
    }

    public void setConsequence(String consequence) {
        this.consequence = consequence;
    }
}
