package com.voicemap.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    /** 微信小程序 wx.login() 返回的 code */
    @NotBlank(message = "code 不能为空")
    private String code;
}
