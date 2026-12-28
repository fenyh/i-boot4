package com.i.boot.admin.starter.service;

import com.i.boot.admin.starter.dto.CaptchaOutDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:16
 * @description :
 */
public interface CaptchaService {

    /**
     * 直接浏览器输出
     *
     * @param request
     * @param response
     */
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response);

    /**
     * base64输出
     *
     * @return
     */
    public CaptchaOutDto getCaptcha();

    /**
     * 校验图形验证码
     *
     * @param request
     * @param key
     * @param captchaText
     * @return
     */
    public Boolean checkCaptcha(HttpServletRequest request, String key, String captchaText);
}
