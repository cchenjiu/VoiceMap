package com.voicemap.controller;

import com.voicemap.dto.response.ApiResponse;
import com.voicemap.exception.BusinessException;
import com.voicemap.service.CosService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件上传接口（需登录）
 */
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final CosService cosService;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    /**
     * 上传音频文件
     * POST /api/upload/audio
     */
    @PostMapping("/audio")
    public ApiResponse<Map<String, String>> uploadAudio(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("audio/")) {
            throw new BusinessException("仅支持音频文件");
        }
        try {
            String url = cosService.upload(file, "audio/");
            return ApiResponse.success(Map.of("url", url));
        } catch (Exception e) {
            throw new BusinessException("上传失败: " + e.getMessage());
        }
    }
}
