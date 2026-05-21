package com.voicemap.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 通过反射设置测试用的 secret 和 expiration
        setField(jwtUtil, "secret", "TestSecretKeyForJwtTokenGeneration2024!!");
        setField(jwtUtil, "expiration", 604800000L); // 7天
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void generateToken_shouldReturnNonNull() {
        String token = jwtUtil.generateToken(1001L);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void getUserIdFromToken_shouldReturnCorrectUserId() {
        Long userId = 1001L;
        String token = jwtUtil.generateToken(userId);

        Long extracted = jwtUtil.getUserIdFromToken(token);

        assertEquals(userId, extracted);
    }

    @Test
    void getUserIdFromToken_differentUsers_shouldReturnDifferentIds() {
        String token1 = jwtUtil.generateToken(1001L);
        String token2 = jwtUtil.generateToken(2002L);

        assertEquals(1001L, jwtUtil.getUserIdFromToken(token1));
        assertEquals(2002L, jwtUtil.getUserIdFromToken(token2));
    }

    @Test
    void validateToken_validToken_shouldReturnTrue() {
        String token = jwtUtil.generateToken(1001L);

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_tamperedToken_shouldReturnFalse() {
        String token = jwtUtil.generateToken(1001L);
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";

        assertFalse(jwtUtil.validateToken(tampered));
    }

    @Test
    void validateToken_emptyToken_shouldReturnFalse() {
        assertFalse(jwtUtil.validateToken(""));
        assertFalse(jwtUtil.validateToken(null));
    }
}
