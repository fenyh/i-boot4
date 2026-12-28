package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysDicData;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysDicDataService;
import com.i.boot.system.base.service.SysDicTypeService;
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
 * @date : Created in 2024/4/1 17:25
 * @description :
 */
@Tag(name = "字典管理")
@RestController
@RequestMapping("/sys/admin/dic")
@SaCheckRole(value = {"admin"})
public class SysDicTypeDataController {

    @Resource
    private SysDicTypeService sysDicTypeService;

    @Resource
    private SysDicDataService sysDicDataService;


    @Operation(summary = "新增字典类型")
    @PostMapping("/type/add")
    @OperationLog(moduleName = "字典管理", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:dic:type:add")
    public Boolean addDicType(@RequestBody @Validated(ValidatedAddGroup.class) SysDicTypeInDto dto) {
        return sysDicTypeService.addDicType(dto);
    }

    @Operation(summary = "修改字典类型")
    @PostMapping("/type/update")
    @OperationLog(moduleName = "字典管理", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:dic:type:update")
    public Boolean updateDicType(@RequestBody @Validated(ValidatedUpdateGroup.class) SysDicTypeInDto dto) {
        dto.validId();
        return sysDicTypeService.updateDicType(dto);
    }

    @Operation(summary = "删除字典类型")
    @PostMapping("/type/del")
    @OperationLog(moduleName = "字典管理", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:dic:type:del")
    public Boolean delDicType(@RequestBody @Valid BaseValidIdIdDto dto) {
        return sysDicTypeService.delDicType(dto);
    }

    @Operation(summary = "查询字典类型")
    @GetMapping("/type/get")
    //@UOperationLog(moduleName = "字典管理", operation = IOperationLogEnum.QUERY)
    //@SaCheckPermission("sys:dic:type:get")
    @SaIgnore
    public SysDicTypeOutDto getDicType(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysDicTypeService.getById(dto.getId()), SysDicTypeOutDto.class);
    }

    @Operation(summary = "查询字典数据")
    @GetMapping("/data/get")
    //@UOperationLog(moduleName = "字典管理", operation = IOperationLogEnum.QUERY)
    @SaCheckPermission("sys:dic:data:get")
    public SysDicDataOutDto getDicData(@ParameterObject @Valid BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysDicDataService.getById(dto.getId()), SysDicDataOutDto.class);
    }

    @Operation(summary = "分页字典类型")
    @GetMapping("/type/page")
    //@UOperationLog(moduleName = "字典管理", operation = IOperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:dic:type:page")
    public PageResult<SysDicTypeOutDto> pageDicType(@ParameterObject @Valid SysDicTypePageDto dto) {
        return sysDicTypeService.pageDicType(dto);
    }

    @Operation(summary = "新增数据字典")
    @PostMapping("/data/add")
    @OperationLog(moduleName = "字典内容", operation = OperationLogEnum.ADD)
    @SaCheckPermission("sys:dic:data:add")
    public Boolean addDicData(@RequestBody @Validated(ValidatedAddGroup.class) SysDicDataInDto dto) {
        return sysDicDataService.addDicData(dto);
    }

    @Operation(summary = "修改数据字典")
    @PostMapping("/data/update")
    @OperationLog(moduleName = "字典内容", operation = OperationLogEnum.UPDATE)
    @SaCheckPermission("sys:dic:data:update")
    public Boolean updateDicData(@RequestBody @Validated(ValidatedUpdateGroup.class) SysDicDataInDto dto) {
        dto.validId();
        return sysDicDataService.updateById(BeanUtils.toBean(dto, SysDicData.class));
    }

    @Operation(summary = "删除数据字典")
    @PostMapping("/data/del")
    @OperationLog(moduleName = "字典内容", operation = OperationLogEnum.DEL)
    @SaCheckPermission("sys:dic:data:del")
    public Boolean delDicData(@RequestBody @Valid BaseValidIdIdDto dto) {
        return sysDicDataService.delDicData(dto);
    }


    @Operation(summary = "全部字典枚举")
    @GetMapping("/type/all")
    //@UOperationLog(moduleName = "字典内容", operation = IOperationLogEnum.QUERY_LIST)
    //@SaCheckPermission("sys:dic:type:all")
    @SaIgnore
    public List<SysDicTypeEnumOutDto> allDicType(@ParameterObject @Valid SysDicDataStatusInDto dto) {
        return sysDicDataService.allDicType(dto);
    }

    @Operation(summary = "单个字典枚举（根据DicTypeCode）,过滤可用状态")
    @GetMapping("/type/one")
    //@UOperationLog(moduleName = "字典内容", operation = IOperationLogEnum.QUERY)
    //@SaCheckPermission("sys:dic:type:one")
    @SaIgnore
    public SysDicTypeEnumOutDto oneDicType(@ParameterObject @Valid SysDicDataPageDto dto) {
        return sysDicDataService.oneDicType(dto);
    }

    @Operation(summary = "单个字典枚举列表（根据DicTypeCode）")
    @GetMapping("/type/list")
    //@UOperationLog(moduleName = "字典内容", operation = IOperationLogEnum.QUERY)
    //@SaCheckPermission("sys:dic:status:one")
    @SaIgnore
    public List<SysDicDataOutDto> oneDicTypeList(@ParameterObject @Valid SysDicDataTypeInDto dto) {

        return sysDicDataService.oneDicTypeList(dto);
    }
}
