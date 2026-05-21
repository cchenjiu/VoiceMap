package com.voicemap.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voicemap.dto.request.LoginRequest;
import com.voicemap.service.AuthService;
import com.voicemap.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private AuthService authService;

    @MockBean
    private RedisConnectionFactory redisConnectionFactory;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void login_shouldReturnToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setCode("test_wx_code");

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(Map.of("token", "jwt_test_token", "userId", 1L, "nickname", "声音旅行者"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("jwt_test_token"))
                .andExpect(jsonPath("$.data.userId").value(1));
    }

    @Test
    void login_emptyCode_shouldReturn400() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setCode("");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void login_wxApiFailure_shouldThrowException() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setCode("invalid_code");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("微信登录失败: invalid code"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
