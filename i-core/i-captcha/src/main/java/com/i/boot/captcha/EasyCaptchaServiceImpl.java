package com.i.boot.captcha;

import cn.hutool.core.util.StrUtil;
import com.wf.captcha.SpecCaptcha;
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
@Service("easyCaptchaService")
@ConditionalOnProperty(name = "i.captcha.client", havingValue = "easy", matchIfMissing = true)
public class EasyCaptchaServiceImpl extends AbsCaptchaService {

    @Override
    public CaptchaOutDto getCaptcha(HttpServletRequest request) {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 5);
        String uuid = UUID.randomUUID().toString();
        CaptchaOutDto captchaOutDto = new CaptchaOutDto();
        captchaOutDto.setCaptchaKey(uuid);
        captchaOutDto.setCaptchaBase64(specCaptcha.toBase64());
        String key = StrUtil.format("{}{}", CAPTCHA_KEY, uuid);
        request.setAttribute(key, specCaptcha.text().toLowerCase());
        return captchaOutDto;
    }

    @SneakyThrows
    @Override
    public void createCaptchaText(HttpServletRequest request, HttpServletResponse response) {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 5);
        String captionText = specCaptcha.text().toLowerCase();
        request.getSession().setAttribute("captcha", captionText);
        specCaptcha.out(response.getOutputStream());
    }


}
