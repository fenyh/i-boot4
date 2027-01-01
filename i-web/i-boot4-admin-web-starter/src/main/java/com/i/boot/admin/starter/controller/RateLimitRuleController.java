package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.SysRateLimitRuleInDto;
import com.i.boot.admin.starter.dto.SysRateLimitRuleOutDto;
import com.i.boot.admin.starter.dto.SysRateLimitRulePageDto;
import com.i.boot.system.base.domain.SysRateLimitRule;
import com.i.boot.system.base.service.SysRateLimitRuleService;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.constant.RateLimitEnum;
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

@Tag(name = "流控配置")
@RestController
@RequestMapping("/sys/admin/rate/limit/rule")
@ConditionalOnProperty(name = "i-boot.admin.rate-limit.enabled", havingValue = "true")
public class RateLimitRuleController {

    @Resource
    private SysRateLimitRuleService service;

    @Operation(summary = "新增流控规则")
    @PostMapping("/add")
    @SaCheckPermission("sys:rate:limit:add")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.ADD)
    public boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysRateLimitRuleInDto dto) {
        return service.save(toRule(dto));
    }

    @Operation(summary = "修改流控规则")
    @PostMapping("/update")
    @SaCheckPermission("sys:rate:limit:update")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.UPDATE)
    public boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) SysRateLimitRuleInDto dto) {
        return service.updateById(toRule(dto));
    }

    @Operation(summary = "删除流控规则")
    @PostMapping("/del")
    @SaCheckPermission("sys:rate:limit:del")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.DEL)
    public boolean remove(@RequestBody @Validated BaseValidIdIdDto dto) {
        return service.removeById(dto.getId());
    }

    @Operation(summary = "流控规则详情")
    @GetMapping("/get")
    @SaCheckPermission("sys:rate:limit:get")
    public SysRateLimitRuleOutDto getInfo(@ParameterObject @Validated BaseValidIdIdDto dto) {
        return BeanUtils.toBean(service.getById(dto.getId()), SysRateLimitRuleOutDto.class);
    }

    @Operation(summary = "分页查询流控规则")
    @GetMapping("/page")
    @SaCheckPermission("sys:rate:limit:page")
    public PageResult<SysRateLimitRuleOutDto> page(@ParameterObject SysRateLimitRulePageDto dto) {
        Page<SysRateLimitRuleOutDto> result = QueryChain.of(SysRateLimitRule.class)
                .from(SysRateLimitRule.class)
                .eq(SysRateLimitRule::getApiUri, dto.getApiUri())
                .eq(SysRateLimitRule::getDicStatus, dto.getDicStatus())
                .eq(SysRateLimitRule::getDicLimit, dto.getDicLimit())
                .orderBy(SysRateLimitRule::getUpdateTime)
                .asc()
                .pageAs(Page.of(dto.getPageIndex(), dto.getPageSize()), SysRateLimitRuleOutDto.class);
        return new PageResult<>(result);
    }

    private SysRateLimitRule toRule(SysRateLimitRuleInDto dto) {
        StatusEnum.validStatus(dto.getDicStatus());
        RateLimitEnum.validStatus(dto.getDicLimit());
        CheckUtil.isTrueThrow(dto.getApiUri().isBlank() || dto.getApiUri().length() > 64)
                .throwMessage("接口 URI 不能为空且不能超过 64 个字符");
        CheckUtil.isTrueThrow(dto.getLimitForPeriod() < 1 || dto.getLimitRefreshPeriod() < 1)
                .throwMessage("限流次数和时间窗口必须为正整数");
        return BeanUtils.toBean(dto, SysRateLimitRule.class);
    }
}
