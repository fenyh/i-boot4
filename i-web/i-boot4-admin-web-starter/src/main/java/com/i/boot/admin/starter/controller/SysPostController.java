package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysPost;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysPostService;
import com.i.boot.web.core.utils.BeanUtils;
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
 * @date : Created in 2024/4/2 14:36
 * @description :
 */
@Tag(name = "岗位管理")
@RestController
@RequestMapping("/sys/admin/post")
public class SysPostController {

    @Resource
    private SysPostService sysPostService;

    @Operation(summary = "新增岗位")
    @PostMapping("/add")
    @OperationLog(moduleName = "岗位管理", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:post:add")
    public Boolean addPost(@RequestBody @Validated(ValidatedAddGroup.class) SysPostInDto dto) {
        return sysPostService.save(BeanUtils.toBean(dto, SysPost.class));
    }

    @Operation(summary = "删除岗位")
    @PostMapping("/del")
    @OperationLog(moduleName = "岗位管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:post:del")
    public Boolean delPost(@RequestBody @Valid BaseValidIdIdDto dto) {
        dto.validId();
        return sysPostService.removeById(dto.getId());
    }

    @Operation(summary = "修改岗位")
    @PostMapping("/update")
    @SaCheckPermission("sys:post:update")
    @OperationLog(moduleName = "岗位管理", operation = OperationLogEnum.UPDATE)
    public Boolean updatePost(@RequestBody @Validated(ValidatedUpdateGroup.class) SysPostInDto dto) {
        dto.validId();
        return sysPostService.updateById(BeanUtils.toBean(dto, SysPost.class));
    }


    @Operation(summary = "查询岗位")
    @GetMapping("/get")
    //@UOperationLog(moduleName = "岗位管理", operation = IOperationLogEnum.QUERY)
    @SaCheckPermission("sys:post:get")
    public SysPostOutDto getPost(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysPostService.getById(dto.getId()), SysPostOutDto.class);
    }

    @Operation(summary = "岗位列表")
    @GetMapping("/list")
    //@UOperationLog(moduleName = "岗位管理", operation = IOperationLogEnum.QUERY_LIST)
    //@SaCheckPermission("sys:post:list")
    public List<SysPostOutDto> listPost() {
        return sysPostService.listPost();
    }

    @Operation(summary = "岗位分页")
    @GetMapping("/page")
    @SaCheckPermission("sys:post:page")
    // @UOperationLog(moduleName = "岗位管理", operation = IOperationLogEnum.QUERY_PAGE)
    public PageResult<SysPostOutDto> pagePost(@ParameterObject @Valid SysPostPageDto dto) {
        return sysPostService.pagePost(dto);
    }
}
