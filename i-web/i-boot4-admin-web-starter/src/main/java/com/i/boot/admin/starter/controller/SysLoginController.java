package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import com.i.boot.admin.starter.annotation.LoginLog;
import com.i.boot.admin.starter.dto.SysLoginUserInDto;
import com.i.boot.admin.starter.dto.SysUserDetailsOutDto;
import com.i.boot.admin.starter.service.SysUserService;
import com.i.boot.web.core.constant.LoginLogEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : hui
 * @date : Created in 2024/3/31 11:02
 * @description :
 */

@Tag(name = "登录注销")
@RestController
@RequestMapping("/sys/admin/user")
public class SysLoginController {

    @Resource
    private SysUserService sysUserService;

    @SaIgnore
    @Operation(summary = "登录")
    @PostMapping("/login")
    @LoginLog(operation = LoginLogEnum.LOGIN)
    public SysUserDetailsOutDto login(HttpServletRequest request, @RequestBody @Valid SysLoginUserInDto dto) {

        return sysUserService.login(request, dto);
    }

    @SaCheckLogin
    @Operation(summary = "注销登录")
    @PostMapping("/logout")
    public void logout() {
        StpUtil.logout();
    }

}
