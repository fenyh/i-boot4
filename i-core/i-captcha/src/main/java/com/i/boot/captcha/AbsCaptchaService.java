package com.i.boot.captcha;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.SneakyThrows;

import java.util.Objects;

/**
 * @author : hui
 * date : 2026/2/10 11:04
 * description :
 */
public abstract class AbsCaptchaService implements CaptchaService {

    protected static final String CAPTCHA_KEY = "captcha:";


    @SneakyThrows
    @Override
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response) {
        // 设置请求头为输出图片类型
        response.setContentType("image/gif");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        // 三个参数分别为宽、高、位数
        HttpSession requestSession = request.getSession();
        //5分钟失效
        requestSession.setMaxInactiveInterval(5 * 60);
        createCaptchaText(request, response);
    }

    public abstract void createCaptchaText(HttpServletRequest request, HttpServletResponse response);

    @Override
    public Boolean checkCaptcha(HttpServletRequest request, String captchaText) {
        // 获取session中的验证码
        String sessionCode = Convert.toStr(request.getSession().getAttribute("captcha"));
        // 判断验证码（统一转小写比较，避免大小写敏感问题）
        boolean result = captchaText != null && Objects.equals(sessionCode, captchaText.trim().toLowerCase());
        request.getSession().removeAttribute("captcha");
        return result;
    }

    @Override
    public Boolean checkCaptcha(HttpServletRequest request, String uuid, String captchaText) {
        String key = StrUtil.format("{}{}", CAPTCHA_KEY, uuid);
        String sessionCaptcha = (String) request.getSession().getAttribute(key);
        boolean result = sessionCaptcha != null && sessionCaptcha.equalsIgnoreCase(captchaText);
        request.getSession().removeAttribute(key);
        return result;
    }
}

