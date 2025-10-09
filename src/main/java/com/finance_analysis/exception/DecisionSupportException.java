package com.finance_analysis.exception;

public class DecisionSupportException extends RuntimeException {

    public DecisionSupportException(String message) {
        super(message);
    }

    public DecisionSupportException(String message, Throwable cause) {
        super(message, cause);
    }
}
