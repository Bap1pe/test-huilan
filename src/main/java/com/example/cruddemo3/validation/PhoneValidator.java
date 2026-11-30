package com.example.cruddemo3.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 手机号校验器：11 位数字，且以 13/14/15/17/18/19 开头。
 * 允许为空（是否必填由 @NotBlank 等注解控制）。
 */
public class PhoneValidator implements ConstraintValidator<Phone, String> {

    /** 11 位数字，且以 13/14/15/17/18/19 开头 */
    private static final String PHONE_REGEX = "^(13|14|15|17|18|19)\\d{9}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 空值交由 @NotBlank / @NotNull 处理
        if (value == null || value.isBlank()) {
            return true;
        }
        return value.matches(PHONE_REGEX);
    }
}
