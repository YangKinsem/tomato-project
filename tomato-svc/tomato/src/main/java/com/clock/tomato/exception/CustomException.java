package com.clock.tomato.exception;

/**
 * 自定义业务异常
 */
public class CustomException extends RuntimeException {
    private int code;

    public CustomException(int code, String message) {
        super(message);
        this.code = code;
    }

    public CustomException(String message) {
        super(message);
        this.code = 500;
    }

    public int getCode() {
        return code;
    }
} 