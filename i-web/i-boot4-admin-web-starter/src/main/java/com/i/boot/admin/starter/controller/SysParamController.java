package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysParam;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysParamService;
import com.i.boot.web.core.utils.BeanUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author : hui
 * @date : Created in 2024/3/30 11:49
 * @description :
 */
@Tag(name = "参数配置")
@RestController
@RequestMapping("/sys/admin/param")
@SaCheckRole(value = {"admin"})
public class SysParamController {

    @Resource
    private SysParamService sysParamService;

    @Operation(summary = "新增参数配置")
    @PostMapping("/add")
    @OperationLog(moduleName = "参数配置", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:param:add")
    public Boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysParamInDto dto) {
        SysParam sysParam = BeanUtils.toBean(dto, SysParam.class);
        return sysParamService.save(sysParam);
    }

    @Operation(summary = "删除参数配置")
    @PostMapping("/del")
    @OperationLog(moduleName = "参数配置", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:param:del")
    public Boolean del(@RequestBody @Valid BaseValidIdIdDto dto) {
        return sysParamService.removeById(dto.getId());
    }

    @Operation(summary = "修改参数配置")
    @PostMapping("/update")
    @OperationLog(moduleName = "参数配置", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:param:update")
    public Boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) SysParamInDto dto) {
        dto.validId();
        SysParam sysParam = BeanUtils.toBean(dto, SysParam.class);
        return sysParamService.updateById(sysParam);
    }

    @Operation(summary = "查参数配置")
    @GetMapping("/get")
    //@UOperationLog(moduleName = "参数配置", operation = IOperationLogEnum.UPDATE)
    @SaCheckPermission("sys:param:get")
    public SysParamOutDto get(@Valid @ParameterObject BaseValidIdIdDto dto) {
        SysParam sysParam = sysParamService.getById(dto.getId());
        CheckUtil.isNullThrow(sysParam).throwMessage("未查到该配置");
        return BeanUtils.toBean(sysParam, SysParamOutDto.class);
    }

    @Operation(summary = "分页列表查询")
    @GetMapping("/page")
    //@UOperationLog(moduleName = "参数配置", operation = IOperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:param:page")
    public PageResult<SysParamOutDto> page(@Valid @ParameterObject SysParamPageDto dto) {
        return sysParamService.page(dto);
    }
}
