package com.voicemap.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.voicemap.dto.request.LoginRequest;
import com.voicemap.entity.User;
import com.voicemap.mapper.UserMapper;
import com.voicemap.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate;

    @Value("${voicemap.wx.app-id}")
    private String appId;

    @Value("${voicemap.wx.app-secret}")
    private String appSecret;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 微信小程序登录
     */
    public Map<String, Object> login(LoginRequest req) {
        // 1. 调用微信 code2Session 接口获取 openId（微信返回 text/plain，需用 String 接收再手动解析）
        String url = UriComponentsBuilder.fromUriString("https://api.weixin.qq.com/sns/jscode2session")
                .queryParam("appid", appId)
                .queryParam("secret", appSecret)
                .queryParam("js_code", req.getCode())
                .queryParam("grant_type", "authorization_code")
                .build()
                .toUriString();

        String body = restTemplate.getForObject(url, String.class);
        Map<String, Object> wxResponse;
        try {
            wxResponse = objectMapper.readValue(body, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("微信接口返回解析失败: {}", body);
            throw new RuntimeException("微信登录失败: 返回格式异常");
        }

        if (wxResponse == null || wxResponse.containsKey("errcode")) {
            String errMsg = wxResponse != null ? (String) wxResponse.get("errmsg") : "微信接口调用失败";
            throw new RuntimeException("微信登录失败: " + errMsg);
        }

        String openid = (String) wxResponse.get("openid");

        // 2. 查找或创建用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname("声音旅行者");
            user.setStatus(1);
            userMapper.insert(user);
            log.info("新用户注册成功，openid={}", openid);
        }

        // 3. 生成 JWT token
        String token = jwtUtil.generateToken(user.getId());

        // 4. token 存入 Redis，设置过期时间
        redisTemplate.opsForValue().set("voicemap:token:" + user.getId(), token, 7, TimeUnit.DAYS);

        return Map.of("token", token, "userId", user.getId(), "nickname", user.getNickname());
    }
}
