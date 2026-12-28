package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.i.boot.admin.starter.dto.CaptchaOutDto;
import com.i.boot.admin.starter.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:13
 * @description :
 */
@SaIgnore
@Tag(name = "图形验证码")
@RestController
@RequestMapping("/sys/admin/captcha")
public class SysCaptchaController {

    @Resource
    private CaptchaService captchaService;

    @Operation(summary = "获取图形验证码(浏览器session方式)")
    @GetMapping("/get1")
    //@UOperationLog(moduleName = "验证码模块", operation = IOperationLogEnum.QUERY)
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response) {

        captchaService.getCaptcha(request, response);
    }

    @Operation(summary = "获取图形验证码(前后端分离)")
    @GetMapping("/get2")
    // @UOperationLog(moduleName = "验证码模块", operation = IOperationLogEnum.QUERY)
    public CaptchaOutDto getCaptcha() {
        return captchaService.getCaptcha();
    }

    /*@Operation(summary = "校验图形验证码")
    @GetMapping("/check")
    public Boolean checkCaptcha(HttpServletRequest request, @RequestParam(required = false) String key, @RequestParam String value) {
        return captchaService.checkCaptcha(request, key, value);
    }*/

}
