package com.i.boot.captcha;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

/**
 * @author : hui
 * date : 2026/2/10 14:23
 * description :
 */
@Configuration
@EnableConfigurationProperties(CaptchaProperties.class)
@ComponentScan(basePackages = "com.i.boot.captcha")
@Slf4j
public class CaptchaConfiguration {

    @Resource
    private CaptchaProperties captchaProperties;

    @Bean
    public CaptchaService iCaptchaService(
            @Qualifier("easyCaptchaService") Optional<CaptchaService> easyOpt,
            @Qualifier("hutoolCaptchaService") Optional<CaptchaService> hutoolOpt) {
        // 获取客户端配置，避免空指针异常
        String clientType = captchaProperties.getClient();

        // 根据配置选择客户端实现
        if (clientType != null && CaptchaProperties.CLIENT_HUTOOL.equalsIgnoreCase(clientType)) {
            if (hutoolOpt.isPresent()) {
                log.info("Using Hutool Captcha client implementation.");
                return hutoolOpt.get();
            } else {
                log.warn("Hutool Captcha client is configured but not available, falling back to Easy Captcha.");
                return easyOpt.orElseThrow(() -> new RuntimeException("No Captcha client implementation available"));
            }
        } else {
            if (easyOpt.isPresent()) {
                log.info("Using Easy Captcha client implementation.");
                return easyOpt.get();
            } else {
                log.warn("Easy Captcha client is not available, falling back to Hutool.");
                return hutoolOpt.orElseThrow(() -> new RuntimeException("No Captcha client implementation available"));
            }
        }
    }
}