package com.finance_analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class PaperOrderRequest {

    @NotBlank(message = "股票代码不能为空")
    private String symbol;

    @NotNull(message = "交易方向不能为空")
    @Pattern(regexp = "BUY|SELL", message = "交易方向仅支持 BUY 或 SELL")
    private String side;

    @Positive(message = "交易数量必须为正数")
    private long quantity;

    @Pattern(regexp = "1min|5min|15min|30min|60min", message = "时间间隔仅支持 1min/5min/15min/30min/60min")
    private String interval;

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public String getInterval() {
        return interval;
    }

    public void setInterval(String interval) {
        this.interval = interval;
    }
}
