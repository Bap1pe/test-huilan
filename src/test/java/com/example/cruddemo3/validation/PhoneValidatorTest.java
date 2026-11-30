package com.example.cruddemo3.validation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * @Phone 自定义校验注解单元测试。
 */
class PhoneValidatorTest {

    private PhoneValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PhoneValidator();
    }

    @Test
    @DisplayName("合法手机号：11位且以13/14/15/17/18/19开头")
    void validPhoneShouldPass() {
        assertTrue(validator.isValid("13812345678", null));
        assertTrue(validator.isValid("14756781234", null));
        assertTrue(validator.isValid("15012345678", null));
        assertTrue(validator.isValid("17612345678", null));
        assertTrue(validator.isValid("18912345678", null));
        assertTrue(validator.isValid("19912345678", null));
    }

    @Test
    @DisplayName("非法手机号应校验失败")
    void invalidPhoneShouldFail() {
        // 位数不足
        assertFalse(validator.isValid("1381234567", null));
        // 位数过多
        assertFalse(validator.isValid("138123456789", null));
        // 含非数字
        assertFalse(validator.isValid("1381234567a", null));
        // 11位但开头不在 13/14/15/17/18/19 中
        assertFalse(validator.isValid("12345678901", null));
        assertFalse(validator.isValid("16612345678", null));
        assertFalse(validator.isValid("20345678901", null));
    }

    @Test
    @DisplayName("空值交由 @NotBlank 处理，校验器放行")
    void nullOrEmptyShouldPass() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
    }
}
