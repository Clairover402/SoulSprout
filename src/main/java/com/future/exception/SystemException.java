package com.future.exception;

public class SystemException extends RuntimeException {
    private final Integer errorCode;
    private final String errorMessage;

    public SystemException(Integer errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    // Getters
    public Integer getErrorCode() {
        return errorCode;
    }
    public String getErrorMessage() {
        return errorMessage;
    }
}

