package com.voicemap.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 明信片视图对象
 */
@Data
public class PostcardVO {

    private Long id;
    private Long userId;
    private String userNickname;
    private String userAvatarUrl;
    private Long soundId;
    private String soundDescription;
    private String soundAudioUrl;
    private String soundEmotionTag;
    private String shareCode;
    private String imageUrl;
    private String posterUrl;
    private String textContent;
    private LocalDateTime createdAt;
}
