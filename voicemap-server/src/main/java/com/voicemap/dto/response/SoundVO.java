package com.voicemap.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SoundVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatarUrl;
    private BigDecimal lng;
    private BigDecimal lat;
    private String emotionTag;
    private String weather;
    private String description;
    private String audioUrl;
    private String waveformUrl;
    private BigDecimal duration;
    private BigDecimal decibel;
    private Integer isPrivate;
    private String auditStatus;
    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;
}
