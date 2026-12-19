package com.example.cruddemo3.common;

/* 处理业务异常*/
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code == null ? 500 : code;
    }

    public Integer getCode() {
        return code;
    }
}
