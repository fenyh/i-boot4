package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.domain.SysMenu;
import com.i.boot.admin.starter.dto.SysMenuInDto;
import com.i.boot.admin.starter.dto.SysMenuOutDto;
import com.i.boot.admin.starter.dto.SysMenuPageDto;
import com.i.boot.admin.starter.service.SysMenuService;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.utils.BeanUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/4/2 09:43
 * @description :
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/sys/admin/menu")
@SaCheckRole(value = {"admin"})
public class SysMenuController {

    @Resource
    private SysMenuService sysMenuService;

    @Operation(summary = "新增菜单")
    @PostMapping("/add")
    @OperationLog(moduleName = "菜单管理", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:menu:add")
    public Boolean addMenu(@RequestBody @Validated(ValidatedAddGroup.class) SysMenuInDto dto) {
        return sysMenuService.save(BeanUtils.toBean(dto, SysMenu.class));
    }

    @Operation(summary = "修改菜单")
    @PostMapping("/update")
    @OperationLog(moduleName = "菜单管理", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:menu:update")
    public Boolean updateMenu(@RequestBody @Validated(ValidatedUpdateGroup.class) SysMenuInDto dto) {
        dto.validId();
        return sysMenuService.updateById(BeanUtils.toBean(dto, SysMenu.class));
    }

    @Operation(summary = "删除菜单")
    @PostMapping("/del")
    @OperationLog(moduleName = "菜单管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:menu:del")
    public Boolean delMenu(@RequestBody @Valid BaseValidIdIdDto dto) {
        dto.validId();
        //boolean removed = sysMenuService.removeById(dto.getId());//下面的递归中已经包含该逻辑
        //需要递归删除子目录
        Boolean deleted = sysMenuService.deleteChildMenuById(dto.getId());
        return deleted;
    }

    @Operation(summary = "菜单详情")
    @GetMapping("/get")
    //@UOperationLog(moduleName = "菜单管理", operation = IOperationLogEnum.QUERY)
    @SaCheckPermission("sys:menu:get")
    public SysMenuOutDto getMenu(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysMenuService.getById(dto.getId()), SysMenuOutDto.class);
    }

    @Operation(summary = "查询全部菜单列表")
    @GetMapping("/list")
    //@UOperationLog(moduleName = "菜单管理", operation = IOperationLogEnum.QUERY_LIST)
    //@SaCheckPermission("sys:menu:list")
    @SaIgnore
    public List<SysMenuOutDto> listMenu(@ParameterObject @Valid SysMenuPageDto dto) {
        return sysMenuService.listMenu(dto);
    }

    @Operation(summary = "查询登录用户菜单")
    @GetMapping("/list/user")
    //@UOperationLog(moduleName = "菜单管理", name = "用户菜单查询", operation = IOperationLogEnum.CUSTOM)
    //@SaCheckPermission("sys:menu:list:user")
    @SaIgnore
    public List<SysMenuOutDto> listUserMenu() {
        Long userId = Convert.toLong(StpUtil.getLoginId());
        if (Objects.equals(RoleTypeConstant.ADMIN.getUserId(), userId)) {
            SysMenuPageDto sysMenuPageDto = new SysMenuPageDto();
            sysMenuPageDto.setDicStatus("1");
            return sysMenuService.listMenu(sysMenuPageDto);
        }
        return sysMenuService.queryMenuListForUserId(userId);
    }
}
