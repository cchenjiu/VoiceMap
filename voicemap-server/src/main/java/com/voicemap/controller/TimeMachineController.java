package com.voicemap.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.dto.response.SoundVO;
import com.voicemap.entity.Sound;
import com.voicemap.entity.User;
import com.voicemap.mapper.SoundMapper;
import com.voicemap.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 时光机接口：按时间维度回顾声音
 */
@RestController
@RequestMapping("/api/timemachine")
@RequiredArgsConstructor
public class TimeMachineController {

    private final SoundMapper soundMapper;
    private final UserMapper userMapper;

    /**
     * 按日期查询历史声音
     * GET /api/timemachine/date?date=2026-05-20
     */
    @GetMapping("/date")
    public ApiResponse<List<SoundVO>> byDate(@RequestParam String date) {
        LocalDateTime start = LocalDateTime.parse(date + "T00:00:00");
        LocalDateTime end = start.plusDays(1);

        List<Sound> sounds = soundMapper.selectList(
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getAuditStatus, "approved")
                        .eq(Sound::getIsPrivate, 0)
                        .between(Sound::getRecordedAt, start, end)
                        .orderByDesc(Sound::getRecordedAt)
        );
        return ApiResponse.success(sounds.stream().map(this::toVO).toList());
    }

    /**
     * 查询某用户的时间线
     * GET /api/timemachine/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<SoundVO>> userTimeline(@PathVariable Long userId) {
        List<Sound> sounds = soundMapper.selectList(
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getUserId, userId)
                        .eq(Sound::getAuditStatus, "approved")
                        .orderByDesc(Sound::getRecordedAt)
                        .last("LIMIT 100")
        );
        return ApiResponse.success(sounds.stream().map(this::toVO).toList());
    }

    private SoundVO toVO(Sound sound) {
        SoundVO vo = new SoundVO();
        vo.setId(sound.getId());
        vo.setUserId(sound.getUserId());
        vo.setLng(sound.getLng());
        vo.setLat(sound.getLat());
        vo.setEmotionTag(sound.getEmotionTag());
        vo.setWeather(sound.getWeather());
        vo.setDescription(sound.getDescription());
        vo.setAudioUrl(sound.getAudioUrl());
        vo.setWaveformUrl(sound.getWaveformUrl());
        vo.setDuration(sound.getDuration());
        vo.setDecibel(sound.getDecibel());
        vo.setIsPrivate(sound.getIsPrivate());
        vo.setAuditStatus(sound.getAuditStatus());
        vo.setRecordedAt(sound.getRecordedAt());
        vo.setCreatedAt(sound.getCreatedAt());

        User user = userMapper.selectById(sound.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatarUrl(user.getAvatarUrl());
        }
        return vo;
    }
}
