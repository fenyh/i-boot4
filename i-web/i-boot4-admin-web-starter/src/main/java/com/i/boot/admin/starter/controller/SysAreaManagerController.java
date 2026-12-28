package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.AreaTree;
import com.i.boot.system.base.dto.AreaTreeAddDto;
import com.i.boot.system.base.dto.AreaTreeOutDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.system.base.service.AreaTreeService;
import com.i.boot.web.core.utils.BeanUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/24 11:13
 * @description :
 */
@Tag(name = "区域管理")
@RestController
@RequestMapping("/sys/admin/area")
@Validated
public class SysAreaManagerController {

    @Resource
    private AreaTreeService areaTreeService;

    @Operation(summary = "根据父级code查询，不传或传0，查一级")
    @GetMapping("/get")
    //@SaCheckPermission("sys:area:get")
    //@UOperationLog(moduleName = "地区管理", operation = IOperationLogEnum.QUERY)
    public List<AreaTreeAddDto> selectAreaTreeForParentCode(@Parameter(description = "父编号") Long pCode) {
        return areaTreeService.selectAreaTreeForParentCode(pCode);
    }

    @Operation(summary = "增加")
    @PostMapping("/add")
    @SaCheckPermission("sys:area:add")
    @OperationLog(moduleName = "地区管理", operation = OperationLogEnum.ADD)
    public Boolean add(@Validated(ValidatedAddGroup.class) @RequestBody AreaTreeAddDto dto) {
        AreaTree areaTree = BeanUtils.toBean(dto, AreaTree.class);
        return areaTreeService.save(areaTree);
    }

    @Operation(summary = "修改")
    @PostMapping("/update")
    @SaCheckPermission("sys:area:update")
    @OperationLog(moduleName = "地区管理", operation = OperationLogEnum.UPDATE)
    public Boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) AreaTreeAddDto dto) {
        dto.validId();
        AreaTree areaTree = BeanUtils.toBean(dto, AreaTree.class);
        return areaTreeService.updateById(areaTree);
    }

    @Operation(summary = "删除")
    @PostMapping("/del")
    @SaCheckPermission("sys:area:del")
    @OperationLog(moduleName = "地区管理", operation = OperationLogEnum.DEL)
    public Boolean del(@Valid @RequestBody BaseValidIdIdDto dto) {
        return areaTreeService.removeById(dto.getId());
    }


    @Operation(summary = "根据code查询全部下级")
    @GetMapping("/child")
    //@SaCheckPermission("sys:area:child")
    public List<AreaTreeOutDto> queryAreaChild(@Valid @NotNull(message = "code不能为空") Integer code) {
        return areaTreeService.queryAreaChild(code);
    }

    @Operation(summary = "根据code查询全部上级")
    @GetMapping("/parent")
    //@SaCheckPermission("sys:area:parent")
    public List<AreaTreeOutDto> queryAreaParent(@Valid @NotNull(message = "code不能为空") Integer code) {
        return areaTreeService.queryAreaParent(code);
    }

}
