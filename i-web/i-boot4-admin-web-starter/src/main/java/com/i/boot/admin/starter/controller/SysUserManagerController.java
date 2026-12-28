package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.admin.starter.service.SysUserService;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author : hui
 * @date : Created in 2024/4/1 11:11
 * @description :
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/sys/admin/user")
public class SysUserManagerController {

    @Resource
    private SysUserService sysUserService;

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    @OperationLog(moduleName = "用户管理", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:user:add")
    public Boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysUserInDto dto) {
        return sysUserService.add(dto);
    }

    @Operation(summary = "修改用户")
    @PostMapping("/update")
    @OperationLog(moduleName = "用户管理", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:user:update")
    public Boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) SysUserUpdateDto dto) {
        dto.validId();
        return sysUserService.update(dto);
    }

    @Operation(summary = "删除用户")
    @PostMapping("/del")
    @OperationLog(moduleName = "用户管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:user:del")
    public Boolean del(@RequestBody @Valid BaseValidIdIdDto dto) {
        return sysUserService.del(dto);
    }

    @Operation(summary = "查询详情")
    @GetMapping("/get")
    //@UOperationLog(moduleName = "用户管理", operation = IOperationLogEnum.QUERY)
    @SaCheckPermission("sys:user:get")
    public SysUserDetailsOutDto get(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return sysUserService.get(dto);
    }

    @Operation(summary = "分页用户")
    @GetMapping("/page")
    //@UOperationLog(moduleName = "用户管理", operation = IOperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:user:page")
    public PageResult<SysUserOutDto> page(@Valid @ParameterObject SysUserPageDto dto) {
        return sysUserService.page(dto);
    }

    @Operation(summary = "重置密码")
    @PostMapping("/reset")
    @OperationLog(moduleName = "用户管理", name = "重置密码", operation = OperationLogEnum.CUSTOM)
    @SaCheckPermission("sys:user:reset")
    public Boolean reset(@RequestBody @Valid SysUserResetPsdInDto dto) {
        return sysUserService.reset(dto);
    }

    @Operation(summary = "修改状态")
    @PostMapping("/changeStatus")
    @OperationLog(moduleName = "用户管理", name = "状态修改", operation = OperationLogEnum.CUSTOM)
    @SaCheckPermission("sys:user:changeStatus")
    public Boolean changeStatus(@RequestBody @Valid ChangeStatusInDto dto) {
        return sysUserService.changeStatus(dto);
    }

}
