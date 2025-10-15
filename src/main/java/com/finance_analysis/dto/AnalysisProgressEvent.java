package com.finance_analysis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 股票分析进度事件
 * 用于向前端实时推送分析处理进度
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalysisProgressEvent {

    public enum Stage {
        STARTED("开始分析", "started"),
        FETCHING_DATA("访问 Alpha Vantage API", "fetching_data"),
        FORMATTING_DATA("数据格式化", "formatting_data"),
        CALLING_LLM("访问 LLM", "calling_llm"),
        RETRIEVING_RESULT("提取分析结果", "retrieving"),
        PERSISTING("保存分析记录", "persisting"),
        COMPLETED("分析完成", "completed"),
        ERROR("分析失败", "error");

        private final String displayName;
        private final String code;

        Stage(String displayName, String code) {
            this.displayName = displayName;
            this.code = code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getCode() {
            return code;
        }
    }

    private String stockCode;
    private Stage stage;
    private String stageDisplay;
    private String stageCode;
    private String message;
    private String llmModel;
    private Integer progress;  // 0-100
    private Long timestamp;
    private Object data;  // 最终结果数据（仅在 COMPLETED 阶段）
    private String error;  // 错误信息（仅在 ERROR 阶段）

    public AnalysisProgressEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    public static AnalysisProgressEvent create(String stockCode, Stage stage) {
        AnalysisProgressEvent event = new AnalysisProgressEvent();
        event.stockCode = stockCode;
        event.stage = stage;
        event.stageDisplay = stage.getDisplayName();
        event.stageCode = stage.getCode();
        return event;
    }

    public static AnalysisProgressEvent started(String stockCode) {
        AnalysisProgressEvent event = create(stockCode, Stage.STARTED);
        event.message = "开始分析股票 " + stockCode;
        event.progress = 0;
        return event;
    }

    public static AnalysisProgressEvent fetchingData(String stockCode) {
        AnalysisProgressEvent event = create(stockCode, Stage.FETCHING_DATA);
        event.message = "正在从 Alpha Vantage 获取市场数据...";
        event.progress = 20;
        return event;
    }

    public static AnalysisProgressEvent formattingData(String stockCode) {
        AnalysisProgressEvent event = create(stockCode, Stage.FORMATTING_DATA);
        event.message = "正在提取最新交易数据...";
        event.progress = 40;
        return event;
    }

    public static AnalysisProgressEvent callingLLM(String stockCode, String modelName) {
        AnalysisProgressEvent event = create(stockCode, Stage.CALLING_LLM);
        event.message = "正在使用 " + modelName + " 进行智能分析...";
        event.llmModel = modelName;
        event.progress = 60;
        return event;
    }

    public static AnalysisProgressEvent retrieving(String stockCode) {
        AnalysisProgressEvent event = create(stockCode, Stage.RETRIEVING_RESULT);
        event.message = "正在提取分析结果...";
        event.progress = 80;
        return event;
    }

    public static AnalysisProgressEvent persisting(String stockCode) {
        AnalysisProgressEvent event = create(stockCode, Stage.PERSISTING);
        event.message = "正在保存分析记录...";
        event.progress = 90;
        return event;
    }

    public static AnalysisProgressEvent completed(String stockCode, Object result) {
        AnalysisProgressEvent event = create(stockCode, Stage.COMPLETED);
        event.message = "分析完成！";
        event.progress = 100;
        event.data = result;
        return event;
    }

    public static AnalysisProgressEvent error(String stockCode, String errorMessage) {
        AnalysisProgressEvent event = create(stockCode, Stage.ERROR);
        event.message = "分析失败";
        event.error = errorMessage;
        event.progress = 0;
        return event;
    }

    // Getters and Setters

    public String getStockCode() {
        return stockCode;
    }

    public void setStockCode(String stockCode) {
        this.stockCode = stockCode;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public String getStageDisplay() {
        return stageDisplay;
    }

    public void setStageDisplay(String stageDisplay) {
        this.stageDisplay = stageDisplay;
    }

    public String getStageCode() {
        return stageCode;
    }

    public void setStageCode(String stageCode) {
        this.stageCode = stageCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLlmModel() {
        return llmModel;
    }

    public void setLlmModel(String llmModel) {
        this.llmModel = llmModel;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
