package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:45
 * @description :
 */
@Data
public class CaptchaOutDto {

    @Schema(description = "图形验证码Base64")
    public String captchaBase64;

    private String captchaKey;
}
