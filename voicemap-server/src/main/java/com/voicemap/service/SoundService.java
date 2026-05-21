package com.voicemap.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.voicemap.dto.request.SoundUploadRequest;
import com.voicemap.dto.response.SoundVO;
import com.voicemap.entity.Sound;
import com.voicemap.exception.BusinessException;
import com.voicemap.mapper.SoundMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SoundService {

    private final SoundMapper soundMapper;

    /**
     * 区域查询（MySQL 经度纬度范围查询）
     */
    public List<SoundVO> queryByArea(BigDecimal minLng, BigDecimal minLat,
                                      BigDecimal maxLng, BigDecimal maxLat,
                                      String emotionTag, int page, int size) {
        int offset = (page - 1) * size;
        List<Sound> sounds = soundMapper.selectSoundsInArea(minLng, minLat, maxLng, maxLat, emotionTag, size, offset);
        return sounds.stream().map(this::toVO).toList();
    }

    /**
     * 时光机：按时间范围筛选
     */
    public List<SoundVO> queryByTimeRange(BigDecimal minLng, BigDecimal minLat,
                                           BigDecimal maxLng, BigDecimal maxLat,
                                           String from, String to) {
        List<Sound> sounds = soundMapper.selectSoundsByTimeRange(minLng, minLat, maxLng, maxLat, from, to);
        return sounds.stream().map(this::toVO).toList();
    }

    /**
     * 查询声音详情
     */
    public SoundVO getSoundDetail(Long id) {
        Sound sound = soundMapper.selectById(id);
        if (sound == null || sound.getDeletedAt() != null) {
            throw new BusinessException("声音不存在");
        }
        if (sound.getIsPrivate() != null && sound.getIsPrivate() == 1) {
            throw new BusinessException(403, "该声音为私密内容");
        }
        return toVO(sound);
    }

    /**
     * 查询声音详情（带用户权限）
     */
    public SoundVO getSoundDetail(Long id, Long requestUserId) {
        Sound sound = soundMapper.selectById(id);
        if (sound == null || sound.getDeletedAt() != null) {
            throw new BusinessException("声音不存在");
        }
        if (sound.getIsPrivate() != null && sound.getIsPrivate() == 1) {
            if (requestUserId == null || !sound.getUserId().equals(requestUserId)) {
                throw new BusinessException(403, "该声音为私密内容");
            }
        }
        return toVO(sound);
    }

    /**
     * 上传声音
     */
    public SoundVO upload(Long userId, SoundUploadRequest req) {
        Sound sound = new Sound();
        sound.setUserId(userId);
        sound.setLng(req.getLng());
        sound.setLat(req.getLat());
        sound.setEmotionTag(req.getEmotionTag());
        sound.setWeather(req.getWeather());
        sound.setDescription(req.getDescription());
        sound.setAudioUrl(req.getAudioUrl());
        sound.setDuration(req.getDuration());
        sound.setDecibel(req.getDecibel());
        sound.setIsPrivate(Boolean.TRUE.equals(req.getIsPrivate()) ? 1 : 0);
        sound.setAuditStatus("approved");
        sound.setIsSeed(0);
        sound.setRecordedAt(req.getRecordedAt() != null ? req.getRecordedAt() : LocalDateTime.now());
        soundMapper.insert(sound);
        return toVO(sound);
    }

    /**
     * 删除声音（软删除）
     */
    public void delete(Long userId, Long soundId) {
        Sound sound = soundMapper.selectById(soundId);
        if (sound == null || sound.getDeletedAt() != null) {
            throw new BusinessException("声音不存在");
        }
        if (!sound.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除他人的声音");
        }
        sound.setDeletedAt(LocalDateTime.now());
        soundMapper.updateById(sound);
    }

    /**
     * 获取最新公开声音（地图展示用）
     */
    public List<SoundVO> getLatestPublic(int size) {
        List<Sound> sounds = soundMapper.selectList(
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getAuditStatus, "approved")
                        .eq(Sound::getIsPrivate, 0)
                        .isNull(Sound::getDeletedAt)
                        .orderByDesc(Sound::getCreatedAt)
                        .last("LIMIT " + size)
        );
        return sounds.stream().map(this::toVO).toList();
    }

    /**
     * 查询用户的声音足迹
     */
    public Page<SoundVO> getUserSounds(Long userId, int page, int size) {
        Page<Sound> pageParam = new Page<>(page, size);
        Page<Sound> soundPage = soundMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Sound>()
                        .eq(Sound::getUserId, userId)
                        .isNull(Sound::getDeletedAt)
                        .orderByDesc(Sound::getCreatedAt));

        Page<SoundVO> result = new Page<>(page, size, soundPage.getTotal());
        result.setRecords(soundPage.getRecords().stream().map(this::toVO).toList());
        return result;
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
        vo.setUserNickname(sound.getUserNickname());
        vo.setUserAvatarUrl(sound.getUserAvatarUrl());
        return vo;
    }
}
