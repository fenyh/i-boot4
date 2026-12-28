package com.i.boot.captcha;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author : hui
 * date : 2026/2/10 10:54
 * description :
 */
@Service("hutoolCaptchaService")
@ConditionalOnProperty(name = "i.captcha.client", havingValue = "hutool", matchIfMissing = false)
public class HutoolCaptchaServiceImpl extends AbsCaptchaService {
    @SneakyThrows
    @Override
    public void createCaptchaText(HttpServletRequest request, HttpServletResponse response) {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(130, 48, 5, 45);
        String captionText = lineCaptcha.getCode();
        request.getSession().setAttribute("captcha", captionText);
        lineCaptcha.write(response.getOutputStream());
    }

    @Override
    public CaptchaOutDto getCaptcha(HttpServletRequest request) {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(130, 48, 5, 45);
        String uuid = UUID.randomUUID().toString();
        CaptchaOutDto captchaOutDto = new CaptchaOutDto();
        captchaOutDto.setCaptchaKey(uuid);
        captchaOutDto.setCaptchaBase64(lineCaptcha.getImageBase64Data());
        String key = StrUtil.format("{}{}", CAPTCHA_KEY, uuid);
        request.getSession().setAttribute(key, lineCaptcha.getCode());
        return captchaOutDto;
    }

}
