package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:05
 * @description :
 */
@Data
public class SysLoginUserInDto {

    @Schema(description = "用户名")
    @NotNull(message = "用户名不能为空")
    private String userName;

    @Schema(description = "密码")
    @NotNull(message = "密码不能为空")
    private String psd;

    @Schema(description = "记住我")
    private Boolean rememberMe = false;

    @Schema(description = "图形验证码")
    @NotNull(message = "图形验证码不能为空")
    private String captcha;

    @Schema(description = "图形验证码（前后端分离模式必填，浏览器模式不填）")
    private String captchaKey;
}
