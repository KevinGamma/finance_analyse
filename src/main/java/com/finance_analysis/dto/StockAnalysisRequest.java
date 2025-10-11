package com.finance_analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class StockAnalysisRequest {

    @NotBlank(message = "Stock code is required")
    @Pattern(regexp = "^[A-Za-z0-9.\\-]{1,12}$", message = "Stock code may include letters, numbers, dots or hyphens (max 12 characters)")
    private String stockCode;

    @NotBlank(message = "Analysis type is required")
    @Pattern(regexp = "COMPREHENSIVE|STRUCTURED", message = "Analysis type must be COMPREHENSIVE or STRUCTURED")
    private String analysisType = "COMPREHENSIVE";

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }

    public String getAnalysisType() {
        return analysisType;
    }

    public void setAnalysisType(String analysisType) {
        this.analysisType = analysisType;
    }
}
