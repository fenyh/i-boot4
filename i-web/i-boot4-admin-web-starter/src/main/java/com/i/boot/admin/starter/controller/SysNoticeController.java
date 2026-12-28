package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysNotice;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysNoticeService;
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
 * @date : Created in 2024/4/2 22:31
 * @description :
 */
@Tag(name = "通知管理")
@RestController
@RequestMapping("/sys/admin/notice")
public class SysNoticeController {

    @Resource
    private SysNoticeService sysNoticeService;

    @Operation(summary = "新增通知")
    @PostMapping("/add")
    @SaCheckPermission("sys:notice:add")
    @OperationLog(moduleName = "通知管理", operation = OperationLogEnum.ADD)
    public Boolean addNotice(@RequestBody @Validated(ValidatedAddGroup.class) SysNoticeInDto dto) {
        return sysNoticeService.save(BeanUtils.toBean(dto, SysNotice.class));
    }

    @Operation(summary = "修改通知")
    @PostMapping("/update")
    @OperationLog(moduleName = "通知管理", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:notice:update")
    public Boolean updateNotice(@RequestBody @Validated(ValidatedUpdateGroup.class) SysNoticeInDto dto) {
        return sysNoticeService.updateById(BeanUtils.toBean(dto, SysNotice.class));
    }

    @Operation(summary = "删除通知")
    @PostMapping("/del")
    @SaCheckPermission("sys:notice:del")
    @OperationLog(moduleName = "通知管理", operation = OperationLogEnum.DEL)
    public Boolean delNotice(@RequestBody @Valid BaseValidIdIdDto dto) {
        return sysNoticeService.removeById(dto.getId());
    }

    @Operation(summary = "查询通知")
    @GetMapping("/get")
    //@UOperationLog(moduleName = "通知管理", operation = IOperationLogEnum.QUERY)
    @SaCheckPermission("sys:notice:get")
    public SysNoticeOutDto getNotice(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysNoticeService.getById(dto.getId()), SysNoticeOutDto.class);
    }

    @Operation(summary = "通知分页")
    @GetMapping("/page")
    //@UOperationLog(moduleName = "通知管理", operation = IOperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:notice:page")
    public PageResult<SysNoticeOutDto> pageNotice(@ParameterObject @Valid SysNoticePageDto dto) {
        return sysNoticeService.pageNotice(dto);
    }
}
