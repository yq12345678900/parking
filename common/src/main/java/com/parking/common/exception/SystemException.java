package com.parking.common.exception;

public class SystemException extends RuntimeException {
    private int code;

    public SystemException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
