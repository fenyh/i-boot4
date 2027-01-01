package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.SysSentinelRuleInDto;
import com.i.boot.admin.starter.dto.SysSentinelRuleOutDto;
import com.i.boot.admin.starter.dto.SysSentinelRulePageDto;
import com.i.boot.system.base.domain.SysSentinelRule;
import com.i.boot.system.base.service.SysSentinelRuleService;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryChain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "热点及熔断配置")
@RestController
@RequestMapping("/sys/admin/sentinel/rule")
@ConditionalOnProperty(name = "i-boot.admin.sentinel.enabled", havingValue = "true")
public class SentinelRuleController {

    @Resource
    private SysSentinelRuleService service;

    @Operation(summary = "新增热点及熔断规则")
    @PostMapping("/add")
    @SaCheckPermission("sys:sentinel:add")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.ADD)
    public boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysSentinelRuleInDto dto) {
        return service.save(toRule(dto));
    }

    @Operation(summary = "修改热点及熔断规则")
    @PostMapping("/update")
    @SaCheckPermission("sys:sentinel:update")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.UPDATE)
    public boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) SysSentinelRuleInDto dto) {
        return service.updateById(toRule(dto));
    }

    @Operation(summary = "删除热点及熔断规则")
    @PostMapping("/del")
    @SaCheckPermission("sys:sentinel:del")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.DEL)
    public boolean remove(@RequestBody @Validated BaseValidIdIdDto dto) {
        return service.removeById(dto.getId());
    }

    @Operation(summary = "热点及熔断规则详情")
    @GetMapping("/get")
    @SaCheckPermission("sys:sentinel:get")
    public SysSentinelRuleOutDto getInfo(@ParameterObject @Validated BaseValidIdIdDto dto) {
        return BeanUtils.toBean(service.getById(dto.getId()), SysSentinelRuleOutDto.class);
    }

    @Operation(summary = "分页查询热点及熔断规则")
    @GetMapping("/page")
    @SaCheckPermission("sys:sentinel:page")
    public PageResult<SysSentinelRuleOutDto> page(@ParameterObject SysSentinelRulePageDto dto) {
        Page<SysSentinelRuleOutDto> result = QueryChain.of(SysSentinelRule.class)
                .from(SysSentinelRule.class)
                .eq(SysSentinelRule::getApiUri, dto.getApiUri())
                .eq(SysSentinelRule::getDicStatus, dto.getDicStatus())
                .eq(SysSentinelRule::getDicType, dto.getDicType())
                .eq(SysSentinelRule::getUseLoginToken, dto.getUseLoginToken())
                .orderBy(SysSentinelRule::getUpdateTime)
                .asc()
                .pageAs(Page.of(dto.getPageIndex(), dto.getPageSize()), SysSentinelRuleOutDto.class);
        return new PageResult<>(result);
    }

    private SysSentinelRule toRule(SysSentinelRuleInDto dto) {
        StatusEnum.validStatus(dto.getDicStatus());
        CheckUtil.isTrueThrow(dto.getApiUri().isBlank()).throwMessage("资源不能为空");
        CheckUtil.isFalseThrow("HOT".equals(dto.getDicType()) || "OUT".equals(dto.getDicType()))
                .throwMessage("规则类型必须为 HOT 或 OUT");
        CheckUtil.isTrueThrow(dto.getCount() < 1 || dto.getDurationInSec() == null || dto.getDurationInSec() < 1)
                .throwMessage("阈值和时间窗口必须为正整数");
        CheckUtil.isTrueThrow(dto.getGrade() < 0 || dto.getGrade() > 1).throwMessage("策略必须为 0 或 1");
        return BeanUtils.toBean(dto, SysSentinelRule.class);
    }
}
