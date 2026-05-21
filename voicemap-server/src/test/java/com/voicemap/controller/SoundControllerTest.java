package com.voicemap.controller;

import com.voicemap.dto.response.SoundVO;
import com.voicemap.service.SoundService;
import com.voicemap.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SoundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private SoundService soundService;

    @MockBean
    private RedisConnectionFactory redisConnectionFactory;

    private String validToken;

    @BeforeEach
    void setUp() {
        validToken = jwtUtil.generateToken(1L);
    }

    @Test
    void queryByArea_shouldReturnSounds() throws Exception {
        SoundVO vo = new SoundVO();
        vo.setId(1L);
        vo.setLng(new BigDecimal("121.4700000"));
        vo.setLat(new BigDecimal("31.2300000"));
        vo.setEmotionTag("happy");
        vo.setUserNickname("测试用户");
        vo.setCreatedAt(LocalDateTime.now());

        when(soundService.queryByArea(any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of(vo));

        mockMvc.perform(get("/api/public/sounds")
                        .param("lng1", "121.40")
                        .param("lat1", "31.20")
                        .param("lng2", "121.50")
                        .param("lat2", "31.30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].emotionTag").value("happy"));
    }

    @Test
    void queryByArea_withEmotionFilter_shouldPassFilter() throws Exception {
        when(soundService.queryByArea(any(), any(), any(), any(), eq("calm"), anyInt(), anyInt()))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/public/sounds")
                        .param("lng1", "121.40")
                        .param("lat1", "31.20")
                        .param("lng2", "121.50")
                        .param("lat2", "31.30")
                        .param("emotionTag", "calm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void getSoundDetail_shouldReturnSound() throws Exception {
        SoundVO vo = new SoundVO();
        vo.setId(1L);
        vo.setEmotionTag("nostalgic");
        vo.setDescription("测试描述");

        when(soundService.getSoundDetail(1L)).thenReturn(vo);

        mockMvc.perform(get("/api/public/sounds/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.emotionTag").value("nostalgic"));
    }

    @Test
    void getSoundDetail_notFound_shouldReturnError() throws Exception {
        when(soundService.getSoundDetail(999L))
                .thenThrow(new com.voicemap.exception.BusinessException("声音不存在"));

        mockMvc.perform(get("/api/public/sounds/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("声音不存在"));
    }

    @Test
    void queryByArea_withPagination_shouldPassParams() throws Exception {
        when(soundService.queryByArea(any(), any(), any(), any(), isNull(), eq(2), eq(10)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/public/sounds")
                        .param("lng1", "121.40")
                        .param("lat1", "31.20")
                        .param("lng2", "121.50")
                        .param("lat2", "31.30")
                        .param("page", "2")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
