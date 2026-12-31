package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.service.JobScheduler;
import jakarta.validation.constraints.*;
import java.util.List;
import com.i.boot.admin.starter.dto.SysJobOutDto;
import com.i.boot.admin.starter.dto.SysJobQueryDto;
import com.i.boot.admin.starter.dto.SysJobStartInDto;
import com.i.boot.admin.starter.service.SysJobAdminService;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.dto.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

/**
 * 控制层。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@Tag(name = "定时任务管理")
@RestController
@RequestMapping("/sys/admin/job")
public class SysJobController {

    @Resource
    private SysJobAdminService sysJobAdminService;

    @Resource
    private JobScheduler scheduler;

    @Operation(summary = "手动执行定时任务")
    @SaCheckPermission("sys:job:start")
    @PostMapping("/start")
    @OperationLog(moduleName = "定时任务管理", operation = OperationLogEnum.CUSTOM, name = "手动执行")
    public Boolean startJob(@RequestBody @Valid SysJobStartInDto dto) {
        scheduler.start(dto.getJobName());
        return true;
    }

    @Operation(summary = "修改状态，禁用启用")
    @SaCheckPermission("sys:job:changeStatus")
    @PostMapping("/change/status")
    @OperationLog(moduleName = "定时任务管理", operation = OperationLogEnum.UPDATE)
    public Boolean changeStatus(@RequestBody @Valid Switch dto) {
        scheduler.switchJob(dto.jobName(), dto.dicStatus());
        return true;
    }

    public record Switch(@NotBlank String jobName, @NotNull @Pattern(regexp = "[01]") String dicStatus) {}

    public record Settings(@NotBlank String jobName, @NotBlank @Size(max = 255) String jobCron,
                           @Size(max = 255) String jobDesc, @Size(max = 1024) String jobParam) {}

    @SaCheckPermission("sys:job:configure")
    @PostMapping("/preview")
    public List<String> preview(@RequestBody @Valid Settings dto) {
        return scheduler.preview(dto.jobCron());
    }

    @SaCheckPermission("sys:job:configure")
    @PostMapping("/configure")
    @OperationLog(moduleName = "定时任务管理", operation = OperationLogEnum.UPDATE)
    public Boolean configure(@RequestBody @Valid Settings dto) {
        scheduler.configure(dto.jobName(), dto.jobCron(), dto.jobDesc(), dto.jobParam());
        return true;
    }

    /**
     * 分页查询
     *
     * @param dto 分页对象
     * @return 分页对象
     */
    @Operation(summary = "分页查询")
    @SaCheckPermission("sys:job:page")
    @GetMapping("/page")
    public PageResult<SysJobOutDto> page(@ParameterObject @Valid SysJobQueryDto dto) {
        return sysJobAdminService.page(dto);
    }
}
