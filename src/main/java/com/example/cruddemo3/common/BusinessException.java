package com.example.cruddemo3.common;

/**
 * 业务异常：如“用户不存在”“商品已下架”等，由全局异常处理器统一转换为统一响应格式。
 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(500, message);
    }

    public Integer getCode() {
        return code;
    }
}
