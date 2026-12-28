package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.system.base.dto.LoginLogPageDto;
import com.i.boot.system.base.dto.SysLoginLogOutDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysLoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : hui
 * @date : Created in 2024/4/2 22:51
 * @description :
 */
@Tag(name = "登录日志")
@RestController
@RequestMapping("/sys/admin/login/log")
public class SysLoginLogController {

    @Resource
    private SysLoginLogService sysLoginLogService;

    @Operation(summary = "登录日志分页")
    @GetMapping("/page")
    @SaCheckPermission("sys:login:log:page")
    public PageResult<SysLoginLogOutDto> pageLoginLog(@ParameterObject @Valid LoginLogPageDto dto) {
        return sysLoginLogService.pageLoginLog(dto);
    }
}
