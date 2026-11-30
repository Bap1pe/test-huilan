package com.example.cruddemo3.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * JWT 工具类单元测试：生成与解析、过期/篡改场景。
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String SECRET = "test-secret-key-for-cruddemo3-jwt-unit-test-2026";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 7200000L);
    }

    @Test
    @DisplayName("生成的 Token 应能解析出相同用户名")
    void generateAndParse() {
        String token = jwtUtil.generateToken("zhangsan");
        assertEquals("zhangsan", jwtUtil.parseUsername(token));
    }

    @Test
    @DisplayName("篡改 Token 应解析失败")
    void tamperedTokenShouldFail() {
        String token = jwtUtil.generateToken("zhangsan");
        String tampered = token.substring(0, token.length() - 3) + "abc";
        assertThrows(Exception.class, () -> jwtUtil.parseUsername(tampered));
    }

    @Test
    @DisplayName("不同密钥签发的 Token 应校验失败（模拟伪造）")
    void forgedTokenShouldFail() {
        String token = jwtUtil.generateToken("zhangsan");
        JwtUtil other = new JwtUtil();
        ReflectionTestUtils.setField(other, "secret", SECRET + "-other");
        ReflectionTestUtils.setField(other, "expirationMs", 7200000L);
        assertThrows(SignatureException.class, () -> other.parseUsername(token));
    }
}
