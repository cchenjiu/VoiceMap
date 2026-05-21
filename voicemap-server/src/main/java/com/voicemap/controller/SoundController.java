package com.voicemap.controller;

import com.voicemap.dto.request.SoundUploadRequest;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.dto.response.SoundVO;
import com.voicemap.exception.BusinessException;
import com.voicemap.service.SoundService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sounds")
@RequiredArgsConstructor
public class SoundController {

    private final SoundService soundService;

    /**
     * 上传声音（需登录）
     * POST /api/sounds
     */
    @PostMapping
    public ApiResponse<SoundVO> upload(@Valid @RequestBody SoundUploadRequest req,
                                       HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return ApiResponse.success(soundService.upload(userId, req));
    }

    /**
     * 删除声音（需登录）
     * DELETE /api/sounds/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        soundService.delete(userId, id);
        return ApiResponse.success();
    }

    /**
     * 声音详情（需登录，可查看自己的私密声音）
     * GET /api/sounds/{id}
     */
    @GetMapping("/{id}")
    public ApiResponse<SoundVO> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ApiResponse.success(soundService.getSoundDetail(id, userId));
    }

    /**
     * 我的声音足迹（需登录）
     * GET /api/sounds/my?page=1&size=20
     */
    @GetMapping("/my")
    public ApiResponse<?> mySounds(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return ApiResponse.success(soundService.getUserSounds(userId, page, size));
    }
}
