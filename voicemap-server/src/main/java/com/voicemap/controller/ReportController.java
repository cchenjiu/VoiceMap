package com.voicemap.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.entity.Report;
import com.voicemap.entity.Sound;
import com.voicemap.exception.BusinessException;
import com.voicemap.mapper.ReportMapper;
import com.voicemap.mapper.SoundMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 举报接口
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportMapper reportMapper;
    private final SoundMapper soundMapper;

    /**
     * 提交举报（需登录）
     * POST /api/reports
     */
    @PostMapping
    public ApiResponse<Void> create(@RequestBody Report report, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        if (report.getSoundId() == null) {
            throw new BusinessException("举报目标不能为空");
        }
        if (report.getReason() == null || report.getReason().isBlank()) {
            throw new BusinessException("举报原因不能为空");
        }

        // 校验声音存在
        Sound sound = soundMapper.selectById(report.getSoundId());
        if (sound == null || sound.getDeletedAt() != null) {
            throw new BusinessException("声音不存在");
        }

        // 防止重复举报
        Long existingCount = reportMapper.selectCount(
                new LambdaQueryWrapper<Report>()
                        .eq(Report::getReporterId, userId)
                        .eq(Report::getSoundId, report.getSoundId())
        );
        if (existingCount > 0) {
            throw new BusinessException("你已经举报过该声音");
        }

        report.setReporterId(userId);
        report.setStatus("pending");
        reportMapper.insert(report);
        return ApiResponse.success();
    }
}
