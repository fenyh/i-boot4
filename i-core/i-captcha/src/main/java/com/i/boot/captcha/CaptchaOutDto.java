package com.i.boot.captcha;

import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:45
 * @description :
 */
@Data
public class CaptchaOutDto {

    public String captchaBase64;

    private String captchaKey;
}
