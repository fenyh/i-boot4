package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.admin.starter.service.SysRoleService;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.dto.BasePageDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/1 23:05
 * @description :
 */
@Tag(name = "角色管理")
@RestController
@RequestMapping("/sys/admin/role")
public class SysRoleMangerController {

    @Resource
    private SysRoleService sysRoleService;

    @Operation(summary = "新增角色")
    @PostMapping("/add")
    @SaCheckPermission("sys:role:add")
    @OperationLog(moduleName = "角色管理", operation = OperationLogEnum.ADD)
    public Boolean addRole(@RequestBody @Validated(ValidatedAddGroup.class) RoleMangerInDto dto) {
        return sysRoleService.addRole(dto);
    }

    @Operation(summary = "修改角色")
    @PostMapping("/update")
    @SaCheckPermission("sys:role:update")
    @OperationLog(moduleName = "角色管理", operation = OperationLogEnum.UPDATE)
    public Boolean updateRole(@RequestBody @Validated(ValidatedUpdateGroup.class) RoleMangerInDto dto) {
        dto.validId();
        return sysRoleService.updateRole(dto);
    }

    @Operation(summary = "删除角色")
    @PostMapping("/del")
    @OperationLog(moduleName = "角色管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:role:del")
    public Boolean delRole(@RequestBody @Valid BaseValidIdIdDto dto) {
        dto.validId();
        return sysRoleService.delRole(dto);
    }

    @Operation(summary = "查询角色详情")
    @GetMapping("/get")
    @SaCheckPermission("sys:role:get")
    public RoleMangerDetailOutDto getRoleInfo(@Valid @ParameterObject BaseValidIdIdDto dto) {
        return sysRoleService.getRoleInfo(dto);
    }

    @Operation(summary = "分页查询所有角色")
    @GetMapping("/page")
    @SaCheckPermission("sys:role:page")
    //@UOperationLog(moduleName = "角色管理", operation = IOperationLogEnum.QUERY)
    public PageResult<SysRoleOutDto> pageRoleInfo(@Valid @ParameterObject SysRolePageDto dto) {
        return sysRoleService.pageRoleInfo(dto);
    }

    @Operation(summary = "查询角色列表枚举(用户新增下拉选择角色)")
    @GetMapping("/list")
    //@SaCheckPermission("sys:role:list")
    //@UOperationLog(moduleName = "角色管理", name = "角色枚举查询", operation = IOperationLogEnum.CUSTOM)
    public List<SysRoleOutDto> listRoleInfo() {
        return sysRoleService.listRoleInfo();
    }

    @Operation(summary = "分配用户")
    @PostMapping("/user/add")
    @SaCheckPermission("sys:role:user:add")
    @OperationLog(moduleName = "角色管理", name = "角色分配用户", operation = OperationLogEnum.CUSTOM)
    public Boolean roleAddUser(@RequestBody @Valid RoleAddUserInDto dto) {
        return sysRoleService.roleAddUser(dto);
    }

    @Operation(summary = "查询角色id下的用户列表")
    @GetMapping("/user/list")
    // @SaCheckPermission("sys:role:user:list")
    //@UOperationLog(moduleName = "角色管理", name = "角色用户查询", operation = IOperationLogEnum.CUSTOM)
    public PageResult<SysUserOutDto> roleListUser(@Valid @ParameterObject BaseValidIdIdDto dto, @Valid @ParameterObject BasePageDto pageDto) {
        return sysRoleService.roleListUser(dto, pageDto);
    }

    @Operation(summary = "查询角色id查询菜单")
    //@SaCheckPermission("sys:role:menu:list")
    @GetMapping("/menu/get")
    public RoleMenuListOutDto getRoleMenuList(@Valid @ParameterObject BaseValidIdIdDto dto) {
        return sysRoleService.getRoleMenuList(dto);
    }

    @Operation(summary = "新增或修改角色id下的菜单")
    @SaCheckPermission("sys:role:menu:add")
    @PostMapping("/menu/add")
    @OperationLog(moduleName = "角色管理", operation = OperationLogEnum.CUSTOM, name = "角色菜单授权")
    public Boolean addRoleMenuList(@Valid @RequestBody AddRoleMenuListInDto dto) {
        return sysRoleService.addRoleMenuList(dto);
    }
}
