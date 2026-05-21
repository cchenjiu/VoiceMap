package com.voicemap.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.dto.response.SoundVO;
import com.voicemap.entity.Sound;
import com.voicemap.entity.User;
import com.voicemap.mapper.DraftMapper;
import com.voicemap.mapper.PostcardMapper;
import com.voicemap.mapper.SoundMapper;
import com.voicemap.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户接口
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;
    private final SoundMapper soundMapper;
    private final DraftMapper draftMapper;
    private final PostcardMapper postcardMapper;

    /**
     * 获取当前用户信息（需登录）
     * GET /api/user/info
     */
    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ApiResponse.error(404, "用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("nickname", user.getNickname());
        data.put("avatarUrl", user.getAvatarUrl());
        return ApiResponse.success(data);
    }

    /**
     * 获取当前用户统计数据（需登录）
     * GET /api/user/stats
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        long soundCount = soundMapper.selectCount(
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getUserId, userId)
                        .isNull(Sound::getDeletedAt)
        );
        long draftCount = draftMapper.selectCount(
                new LambdaQueryWrapper<com.voicemap.entity.Draft>()
                        .eq(com.voicemap.entity.Draft::getUserId, userId)
        );
        long postcardCount = postcardMapper.selectCount(
                new LambdaQueryWrapper<com.voicemap.entity.Postcard>()
                        .eq(com.voicemap.entity.Postcard::getUserId, userId)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("soundCount", soundCount);
        data.put("draftCount", draftCount);
        data.put("postcardCount", postcardCount);
        return ApiResponse.success(data);
    }

    /**
     * 获取当前用户的声音足迹（需登录）
     * GET /api/user/sounds?page=1&size=20
     */
    @GetMapping("/sounds")
    public ApiResponse<List<SoundVO>> mySounds(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        int offset = (page - 1) * size;

        List<Sound> sounds = soundMapper.selectList(
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getUserId, userId)
                        .isNull(Sound::getDeletedAt)
                        .orderByDesc(Sound::getCreatedAt)
                        .last("LIMIT " + size + " OFFSET " + offset)
        );

        List<SoundVO> voList = sounds.stream().map(s -> {
            SoundVO vo = new SoundVO();
            vo.setId(s.getId());
            vo.setLng(s.getLng());
            vo.setLat(s.getLat());
            vo.setEmotionTag(s.getEmotionTag());
            vo.setWeather(s.getWeather());
            vo.setDescription(s.getDescription());
            vo.setAudioUrl(s.getAudioUrl());
            vo.setDuration(s.getDuration());
            vo.setIsPrivate(s.getIsPrivate());
            vo.setRecordedAt(s.getRecordedAt());
            vo.setCreatedAt(s.getCreatedAt());
            return vo;
        }).toList();

        return ApiResponse.success(voList);
    }
}
