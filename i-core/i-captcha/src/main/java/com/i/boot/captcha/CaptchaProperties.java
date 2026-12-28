package com.i.boot.captcha;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author : hui
 * date : 2026/2/10 14:24
 * description :
 */
@ConfigurationProperties(prefix = "i.captcha")
@Data
public class CaptchaProperties {

    public static final String CLIENT_EASY = "easy";
    public static final String CLIENT_HUTOOL = "hutool";

    private String client = CLIENT_EASY; // 默认 captcha
}
