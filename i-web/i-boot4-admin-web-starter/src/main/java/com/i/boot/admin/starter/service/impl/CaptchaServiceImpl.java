package com.i.boot.admin.starter.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.dto.CaptchaOutDto;
import com.i.boot.admin.starter.service.CaptchaService;
import com.i.boot.cache.Cache;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.web.core.constant.ResultEnum;
import com.wf.captcha.SpecCaptcha;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:16
 * @description :
 */
@Service
public class CaptchaServiceImpl implements CaptchaService {


    public final String captcha_key = "captcha:";

    @Resource
    private Cache iCache;

    @SneakyThrows
    @Override
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response) {
        // 设置请求头为输出图片类型
        response.setContentType("image/gif");
        response.setHeader("Pragma", "No-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);
        // 三个参数分别为宽、高、位数
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 5);
        HttpSession requestSession = request.getSession();
        //5分钟失效
        requestSession.setMaxInactiveInterval(5 * 60);
        // 验证码存入session
        requestSession.setAttribute("captcha", specCaptcha.text().toLowerCase());
        // 输出图片流
        specCaptcha.out(response.getOutputStream());
    }

    @Override
    public CaptchaOutDto getCaptcha() {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 5);
        String verCode = specCaptcha.text().toLowerCase();
        String uuid = UUID.randomUUID().toString();
        String key = StrUtil.format("{}{}", captcha_key, uuid);
        //三分钟有效
        iCache.setString(key, verCode, 180L);
        CaptchaOutDto captchaOutDto = new CaptchaOutDto();
        captchaOutDto.setCaptchaKey(uuid);
        captchaOutDto.setCaptchaBase64(specCaptcha.toBase64());
        return captchaOutDto;

    }

    @Override
    public Boolean checkCaptcha(HttpServletRequest request, String captchaKey, String captchaText) {
        //浏览器模式
        if (StrUtil.isEmpty(captchaKey)) {
            // 获取session中的验证码
            String sessionCode = Convert.toStr(request.getSession().getAttribute("captcha"));
            // 判断验证码
            boolean b = captchaText != null && Objects.equals(sessionCode, captchaText.trim().toLowerCase());
            request.getSession().removeAttribute("captcha");
            return b;
        }

        if (StrUtil.isNotEmpty(captchaKey)) {
            String captchaRedisKey = StrUtil.format("{}{}", captcha_key, captchaKey);
            String captchaStr = iCache.getString(captchaRedisKey);
            if (StrUtil.isEmpty(captchaStr)) {
                throw new SystemBaseException(ResultEnum.CAPTCHA_EXPIRE_ERROR.getCode(), ResultEnum.CAPTCHA_EXPIRE_ERROR.getMsg());
            }
            boolean b = captchaText != null && Objects.equals(captchaStr, captchaText.trim().toLowerCase());
            iCache.del(captchaRedisKey);
            return b;
        }
        //未经过验证的 返回false
        return false;
    }
}
