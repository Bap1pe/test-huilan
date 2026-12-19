package com.example.cruddemo3.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义手机号校验注解：
 * - 可作用于字段和方法参数；
 * - 支持自定义校验失败提示信息（默认“手机号格式不正确”）；
 * - 校验逻辑：11 位数字，且以 13/14/15/17/18/19 开头。
 */
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Phone.List.class)
@Constraint(validatedBy = PhoneValidator.class)//引入元注解
public @interface Phone {

    /** 校验失败提示信息，可自定义 */
    String message() default "手机号格式不正确";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** 允许同一位置重复标注（便于演示自定义提示） */
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.PARAMETER})
    @interface List {
        Phone[] value();
    }
}
