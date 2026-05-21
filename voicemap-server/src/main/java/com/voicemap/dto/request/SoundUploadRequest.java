package com.voicemap.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SoundUploadRequest {

    @NotNull(message = "经度不能为空")
    private BigDecimal lng;

    @NotNull(message = "纬度不能为空")
    private BigDecimal lat;

    @NotBlank(message = "情绪标签不能为空")
    private String emotionTag;

    private String weather;

    private String description;

    @NotBlank(message = "音频 URL 不能为空")
    private String audioUrl;

    private BigDecimal duration;

    private BigDecimal decibel;

    private Boolean isPrivate;

    private LocalDateTime recordedAt;
}
