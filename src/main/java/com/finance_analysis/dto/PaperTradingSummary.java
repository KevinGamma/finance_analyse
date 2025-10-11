package com.finance_analysis.dto;

import java.time.LocalDateTime;
import java.util.List;

public class PaperTradingSummary {

    private PaperAccountView account;
    private List<PaperPositionView> positions;
    private List<PaperOrderView> recentOrders;
    private LocalDateTime generatedAt;

    public PaperAccountView getAccount() {
        return account;
    }

    public void setAccount(PaperAccountView account) {
        this.account = account;
    }

    public List<PaperPositionView> getPositions() {
        return positions;
    }

    public void setPositions(List<PaperPositionView> positions) {
        this.positions = positions;
    }

    public List<PaperOrderView> getRecentOrders() {
        return recentOrders;
    }

    public void setRecentOrders(List<PaperOrderView> recentOrders) {
        this.recentOrders = recentOrders;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
