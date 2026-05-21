package com.voicemap.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.request.PostcardCreateRequest;
import com.voicemap.dto.response.ApiResponse;
import com.voicemap.dto.response.PostcardVO;
import com.voicemap.entity.Postcard;
import com.voicemap.entity.Sound;
import com.voicemap.entity.User;
import com.voicemap.exception.BusinessException;
import com.voicemap.mapper.PostcardMapper;
import com.voicemap.mapper.SoundMapper;
import com.voicemap.mapper.UserMapper;
import com.voicemap.util.IdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 明信片接口
 */
@RestController
@RequestMapping("/api/postcards")
@RequiredArgsConstructor
public class PostcardController {

    private final PostcardMapper postcardMapper;
    private final SoundMapper soundMapper;
    private final UserMapper userMapper;

    /**
     * 创建明信片（需登录）
     * POST /api/postcards
     */
    @PostMapping
    public ApiResponse<PostcardVO> create(@Valid @RequestBody PostcardCreateRequest req,
                                          HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        Sound sound = soundMapper.selectById(req.getSoundId());
        if (sound == null || sound.getDeletedAt() != null) {
            throw new BusinessException("声音不存在");
        }
        if (!sound.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能为自己的声音创建明信片");
        }

        Postcard postcard = new Postcard();
        postcard.setUserId(userId);
        postcard.setSoundId(req.getSoundId());
        postcard.setShareCode(IdUtil.generateShareCode());
        postcard.setTextContent(req.getTextContent());
        postcardMapper.insert(postcard);

        return ApiResponse.success(toVO(postcard));
    }

    /**
     * 通过 shareCode 查看明信片（公开接口）
     * GET /api/postcards/share/{shareCode}
     */
    @GetMapping("/share/{shareCode}")
    public ApiResponse<PostcardVO> getByShareCode(@PathVariable String shareCode) {
        Postcard postcard = postcardMapper.selectOne(
                new LambdaQueryWrapper<Postcard>()
                        .eq(Postcard::getShareCode, shareCode)
        );
        if (postcard == null) {
            throw new BusinessException("明信片不存在");
        }
        return ApiResponse.success(toVO(postcard));
    }

    /**
     * 我创建的明信片（需登录）
     * GET /api/postcards/my
     */
    @GetMapping("/my")
    public ApiResponse<List<PostcardVO>> myPostcards(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Postcard> list = postcardMapper.selectList(
                new LambdaQueryWrapper<Postcard>()
                        .eq(Postcard::getUserId, userId)
                        .orderByDesc(Postcard::getCreatedAt)
        );
        List<PostcardVO> vos = toVOBatch(list);
        return ApiResponse.success(vos);
    }

    /**
     * 删除明信片（需登录）
     * DELETE /api/postcards/{id}
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Postcard postcard = postcardMapper.selectById(id);
        if (postcard == null) {
            throw new BusinessException("明信片不存在");
        }
        if (!postcard.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        postcardMapper.deleteById(id);
        return ApiResponse.success();
    }

    private PostcardVO toVO(Postcard postcard) {
        return toVO(postcard, null, null);
    }

    private PostcardVO toVO(Postcard postcard, Map<Long, User> userMap, Map<Long, Sound> soundMap) {
        PostcardVO vo = new PostcardVO();
        vo.setId(postcard.getId());
        vo.setUserId(postcard.getUserId());
        vo.setSoundId(postcard.getSoundId());
        vo.setShareCode(postcard.getShareCode());
        vo.setImageUrl(postcard.getImageUrl());
        vo.setPosterUrl(postcard.getPosterUrl());
        vo.setTextContent(postcard.getTextContent());
        vo.setCreatedAt(postcard.getCreatedAt());

        User user = userMap != null ? userMap.get(postcard.getUserId()) : userMapper.selectById(postcard.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatarUrl(user.getAvatarUrl());
        }

        Sound sound = soundMap != null ? soundMap.get(postcard.getSoundId()) : soundMapper.selectById(postcard.getSoundId());
        if (sound != null) {
            vo.setSoundDescription(sound.getDescription());
            vo.setSoundAudioUrl(sound.getAudioUrl());
            vo.setSoundEmotionTag(sound.getEmotionTag());
        }
        return vo;
    }

    private List<PostcardVO> toVOBatch(List<Postcard> postcards) {
        List<Long> userIds = postcards.stream().map(Postcard::getUserId).distinct().toList();
        List<Long> soundIds = postcards.stream().map(Postcard::getSoundId).distinct().toList();

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
        Map<Long, Sound> soundMap = soundMapper.selectBatchIds(soundIds).stream()
                .collect(Collectors.toMap(Sound::getId, Function.identity()));

        return postcards.stream().map(p -> toVO(p, userMap, soundMap)).toList();
    }
}
