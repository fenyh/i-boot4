package com.i.boot.api.starter.controller;

import com.i.boot.system.base.dto.AreaTreeAddDto;
import com.i.boot.system.base.dto.AreaTreeOutDto;
import com.i.boot.system.base.service.AreaTreeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/24 11:13
 * @description :
 */
@Tag(name = "区域查询")
@RestController
@RequestMapping("/app/base/area")
@Validated
public class AreaApiController {

    @Resource
    private AreaTreeService areaTreeService;


    @Operation(summary = "根据父级code查询，不传或传0，查一级")
    @GetMapping("/get")
    public List<AreaTreeAddDto> selectAreaTreeForParentCode(@Parameter(description = "父编号") Long pCode) {
        return areaTreeService.selectAreaTreeForParentCode(pCode);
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
