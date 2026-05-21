package com.voicemap.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.entity.Draft;
import com.voicemap.exception.BusinessException;
import com.voicemap.mapper.DraftMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 草稿接口
 */
@RestController
@RequestMapping("/api/drafts")
@RequiredArgsConstructor
public class DraftController {

    private final DraftMapper draftMapper;

    /**
     * 我的草稿列表（需登录）
     * GET /api/drafts
     */
    @GetMapping
    public ApiResponse<List<Draft>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Draft> list = draftMapper.selectList(
                new LambdaQueryWrapper<Draft>()
                        .eq(Draft::getUserId, userId)
                        .orderByDesc(Draft::getCreatedAt)
        );
        return ApiResponse.success(list);
    }

    /**
     * 删除草稿（需登录）
     * DELETE /api/drafts/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Draft draft = draftMapper.selectById(id);
        if (draft == null) {
            throw new BusinessException("草稿不存在");
        }
        if (!draft.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        draftMapper.deleteById(id);
        return ApiResponse.success();
    }
}
