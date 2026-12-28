package com.i.boot.captcha;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author : hui
 * date : 2026/2/10 10:44
 * description : 图像验证码组件接口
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
    public CaptchaOutDto getCaptcha(HttpServletRequest request);

    /**
     * 浏览器模式校验图形验证码
     *
     * @param request
     * @return
     */
    public Boolean checkCaptcha(HttpServletRequest request, String captchaText);

    /**
     * 前后端分离模式校验图形验证码
     *
     * @param key
     * @param captchaText
     * @return
     */
    public Boolean checkCaptcha(HttpServletRequest request, String key, String captchaText);

}
