package com.voicemap.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 明信片创建请求
 */
@Data
public class PostcardCreateRequest {

    @NotNull(message = "声音 ID 不能为空")
    private Long soundId;

    private String textContent;
}
