package com.example.cruddemo3.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

/*
  全局异常处理器：将各类异常统一转换为统一响应格式。
  1. 业务错误：返回对应业务码与提示；
  2. 参数校验/绑定错误：返回字段级提示；
  3. 系统错误：统一兜底提示，不向客户端暴露堆栈与内部实现细节。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务错误（Service 层抛出的 BusinessException） */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验 / 绑定失败：返回字段级提示。
     * MethodArgumentNotValidException 继承自 BindException，请求体校验与 @ModelAttribute 绑定失败
     * （Spring 6 同样抛 MethodArgumentNotValidException）都由这一个方法覆盖，无需再单独处理 BindException。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError == null ? "参数校验失败"
                : fieldError.getField() + " " + fieldError.getDefaultMessage();
        return Result.error(400, msg);
    }

    /** {@code @Validated} 配合方法参数上的 {@code @Phone} / {@code @NotBlank} 校验失败 */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraint(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream().findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse("参数校验失败");
        return Result.error(400, msg);
    }

    /** 请求体 JSON 解析失败 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable() {
        return Result.error(400, "请求体格式错误，请检查 JSON 格式");
    }

    /** 参数类型不匹配 / 缺少参数 */
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public Result<Void> handleParamType() {
        return Result.error(400, "请求参数类型或格式不正确");
    }

    /** 系统错误兜底：记录日志但不向客户端暴露堆栈 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统繁忙，请稍后重试");
    }
}
