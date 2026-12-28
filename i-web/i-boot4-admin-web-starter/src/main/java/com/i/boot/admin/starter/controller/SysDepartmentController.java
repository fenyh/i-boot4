package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.domain.SysUser;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysDepartment;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysDepartmentService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.query.QueryChain;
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
 * @date : Created in 2024/4/2 11:40
 * @description :
 */
@Tag(name = "部门管理")
@RestController
@RequestMapping("/sys/admin/department")
public class SysDepartmentController {

    @Resource
    private SysDepartmentService sysDepartmentService;

    @Operation(summary = "新增部门")
    @PostMapping("/add")
    @SaCheckPermission("sys:department:add")
    @OperationLog(moduleName = "部门管理", operation = OperationLogEnum.ADD)
    public Boolean addDepartment(@RequestBody @Validated(ValidatedAddGroup.class) SysDepartmentInDto dto) {
        return sysDepartmentService.save(BeanUtils.toBean(dto, SysDepartment.class));
    }

    @Operation(summary = "删除部门")
    @PostMapping("/del")
    @OperationLog(moduleName = "部门管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:department:del")
    public Boolean delDepartment(@RequestBody @Valid BaseValidIdIdDto dto) {
        boolean existed = QueryChain.of(SysUser.class).eq(SysUser::getDepartmentId, dto.getId())
                .from(SysUser.class)
                .eq(SysUser::getDicStatus, "1").exists();
        CheckUtil.isTrueThrow(existed).throwMessage("请先移除该部门下的所有用户");
        return sysDepartmentService.removeById(dto.getId());
    }

    @Operation(summary = "修改部门")
    @PostMapping("/update")
    @SaCheckPermission("sys:department:update")
    public Boolean updateDepartment(@RequestBody @Validated(ValidatedUpdateGroup.class) SysDepartmentInDto dto) {
        dto.validId();
        return sysDepartmentService.updateById(BeanUtils.toBean(dto, SysDepartment.class));
    }

    @Operation(summary = "查询部门")
    @GetMapping("/get")
    @SaCheckPermission("sys:department:get")
    @OperationLog(moduleName = "部门管理", operation = OperationLogEnum.QUERY)
    public SysDepartmentOutDto getDepartment(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysDepartmentService.getById(dto.getId()), SysDepartmentOutDto.class);
    }

    @Operation(summary = "部门列表枚举")
    @GetMapping("/list")
    @OperationLog(moduleName = "部门管理", operation = OperationLogEnum.QUERY_LIST)
    public List<SysDepartmentOutDto> listDepartment() {
        return sysDepartmentService.listDepartment();
    }

    @Operation(summary = "部门分页")
    @GetMapping("/page")
    @OperationLog(moduleName = "部门管理", operation = OperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:department:page")
    public PageResult<SysDepartmentOutDto> pageDepartment(@ParameterObject @Valid SysDepartmentPageDto dto) {
        return sysDepartmentService.pageDepartment(dto);
    }
}
