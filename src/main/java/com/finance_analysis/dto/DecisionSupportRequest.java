package com.finance_analysis.dto;

import java.util.List;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DecisionSupportRequest {

    public enum DecisionMode {
        OPTION,
        FREE_FORM
    }

    @NotBlank
    private String companyCode;

    @NotNull
    private DecisionMode decisionMode;

    @Size(max = 256)
    private String selectedOption;

    @Size(max = 1024)
    private String freeFormInput;

    private List<String> priorityIndicators;

    private List<String> strategicObjectives;

    @AssertTrue(message = "selectedOption is required when decisionMode is OPTION")
    public boolean isOptionValid() {
        if (decisionMode == DecisionMode.OPTION) {
            return selectedOption != null && !selectedOption.isBlank();
        }
        return true;
    }

    @AssertTrue(message = "freeFormInput is required when decisionMode is FREE_FORM")
    public boolean isFreeFormValid() {
        if (decisionMode == DecisionMode.FREE_FORM) {
            return freeFormInput != null && !freeFormInput.isBlank();
        }
        return true;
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

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getFreeFormInput() {
        return freeFormInput;
    }

    public void setFreeFormInput(String freeFormInput) {
        this.freeFormInput = freeFormInput;
    }

    public List<String> getPriorityIndicators() {
        return priorityIndicators;
    }

    public void setPriorityIndicators(List<String> priorityIndicators) {
        this.priorityIndicators = priorityIndicators;
    }

    public List<String> getStrategicObjectives() {
        return strategicObjectives;
    }

    public void setStrategicObjectives(List<String> strategicObjectives) {
        this.strategicObjectives = strategicObjectives;
    }
}




