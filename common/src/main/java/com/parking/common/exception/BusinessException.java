package com.parking.common.exception;

public class BusinessException extends RuntimeException {
    private int code;

    public BusinessException(String message) {
        super(message);
    }

    public int getCode() {
        return code;
    }
}
