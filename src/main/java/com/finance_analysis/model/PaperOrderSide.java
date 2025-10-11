package com.finance_analysis.model;

public enum PaperOrderSide {
    BUY, SELL;

    public String getValue() {
        return name();
    }

    public static PaperOrderSide fromString(String value) {
        for (PaperOrderSide side : values()) {
            if (side.name().equalsIgnoreCase(value)) {
                return side;
            }
        }
        throw new IllegalArgumentException("Unsupported order side: " + value);
    }
}
