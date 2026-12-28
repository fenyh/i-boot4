package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysOperationLogService;
import com.i.boot.web.core.utils.BeanUtils;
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
 * @date : Created in 2024/4/2 22:59
 * @description :
 */
@Tag(name = "操作日志")
@RestController
@RequestMapping("/sys/admin/operation/log")
public class SysOperationLogController {

    @Resource
    private SysOperationLogService sysOperationLogService;

    @Operation(summary = "操作日志分页")
    @GetMapping("/page")
    @SaCheckPermission("sys:operation:log:page")
    public PageResult<SysOperationLogOutDto> pageOperationLog(@ParameterObject @Valid SysOperationLogPageDto dto) {
        return sysOperationLogService.pageOperationLog(dto);
    }


    @Operation(summary = "操作日志查询")
    @GetMapping("/get")
    @SaCheckPermission("sys:operation:log:get")
    public SysOperationLogDetailsOutDto pageOperationLog(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysOperationLogService.getById(dto.getId()), SysOperationLogDetailsOutDto.class);
    }
}
