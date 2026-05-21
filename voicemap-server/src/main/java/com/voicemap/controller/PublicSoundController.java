package com.voicemap.controller;

import com.voicemap.dto.response.ApiResponse;
import com.voicemap.dto.response.SoundVO;
import com.voicemap.entity.Sound;
import com.voicemap.mapper.SoundMapper;
import com.voicemap.service.SoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公开声音接口（无需登录）
 */
@RestController
@RequestMapping("/api/public/sounds")
@RequiredArgsConstructor
public class PublicSoundController {

    private final SoundService soundService;
    private final SoundMapper soundMapper;
    private final JdbcTemplate jdbcTemplate;

    /**
     * 区域查询 / 最新公开声音
     * GET /api/public/sounds?size=30
     */
    @GetMapping
    public ApiResponse<List<SoundVO>> list(
            @RequestParam(required = false) BigDecimal lng1,
            @RequestParam(required = false) BigDecimal lat1,
            @RequestParam(required = false) BigDecimal lng2,
            @RequestParam(required = false) BigDecimal lat2,
            @RequestParam(required = false) String emotionTag,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size) {
        if (lng1 == null || lat1 == null || lng2 == null || lat2 == null) {
            return ApiResponse.success(soundService.getLatestPublic(size));
        }
        List<SoundVO> list = soundService.queryByArea(lng1, lat1, lng2, lat2, emotionTag, page, size);
        return ApiResponse.success(list);
    }

    @GetMapping("/debug/count")
    public ApiResponse<Map<String, Object>> debugCount() {
        long total = soundMapper.selectCount(null);
        List<Sound> all = soundMapper.selectList(null);
        // raw SQL to verify database
        Long rawCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sounds", Long.class);
        List<Map<String, Object>> rawRows = jdbcTemplate.queryForList("SELECT id, user_id, emotion_tag, audit_status, is_private, deleted_at FROM sounds");
        Map<String, Object> info = new HashMap<>();
        info.put("mybatisTotal", total);
        info.put("rawCount", rawCount);
        info.put("rawRows", rawRows);
        return ApiResponse.success(info);
    }

    /**
     * 声音详情
     * GET /api/public/sounds/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<SoundVO> detail(@PathVariable Long id) {
        return ApiResponse.success(soundService.getSoundDetail(id));
    }
}
