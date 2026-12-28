package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.dto.SysJobQueryDto;
import com.i.boot.admin.starter.dto.SysJobRecordOutDto;
import com.i.boot.admin.starter.service.SysJobAdminService;
import com.i.boot.web.core.dto.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 控制层。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@Tag(name = "定时任务执行记录查询")
@RestController
@RequestMapping("/sys/admin/job/record")
public class SysJobRecordController {

    @Resource
    private SysJobAdminService sysJobAdminService;

    /**
     * 分页查询
     *
     * @param dto 分页对象
     * @return 分页对象
     */
    @Operation(summary = "分页查询")
    @SaCheckPermission("sys:job:record:page")
    @GetMapping("/page")
    public PageResult<SysJobRecordOutDto> page(@ParameterObject @Valid SysJobQueryDto dto) {

        return sysJobAdminService.recordPage(dto);
    }
}