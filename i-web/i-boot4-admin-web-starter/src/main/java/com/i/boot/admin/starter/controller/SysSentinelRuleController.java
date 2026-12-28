package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.SysSentinelRuleInDto;
import com.i.boot.admin.starter.dto.SysSentinelRuleOutDto;
import com.i.boot.admin.starter.dto.SysSentinelRulePageDto;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysSentinelRule;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysSentinelRuleService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryChain;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 热点熔断规则配置管理 控制层。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@Tag(name = "热点及熔断规则配置管理")
@SaCheckRole(value = {"admin"})
@RestController
@RequestMapping("/sys/admin/sentinel/rule")
public class SysSentinelRuleController {

    @Resource
    private SysSentinelRuleService sysSentinelRuleService;


    /**
     * 添加 热点及熔断规则表
     *
     * @param dto 热点及熔断规则表
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @Operation(summary = "添加热点及熔断规则")
    @PostMapping("/add")
    @SaCheckPermission("sys:sentinel:add")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.ADD)
    public boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysSentinelRuleInDto dto) {
        return sysSentinelRuleService.save(BeanUtils.toBean(dto, SysSentinelRule.class));
    }


    /**
     * 根据主键删除热点及熔断规则表
     *
     * @param dto 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @Operation(summary = "根据主键删除热点及熔断规则")
    @PostMapping("/del")
    @SaCheckPermission("sys:sentinel:del")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.DEL)
    public boolean remove(@RequestBody @Validated BaseValidIdIdDto dto) {
        return sysSentinelRuleService.removeById(dto.getId());
    }


    /**
     * 根据主键更新热点及熔断规则表
     *
     * @param dto 热点及熔断规则表
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @Operation(summary = "更新热点及熔断规则")
    @PostMapping("/update")
    @SaCheckPermission("sys:sentinel:update")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.UPDATE)
    public boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) SysSentinelRuleInDto dto) {
        dto.validId();
        return sysSentinelRuleService.updateById(BeanUtils.toBean(dto, SysSentinelRule.class));
    }


    /**
     * 根据热点及熔断规则表主键获取详细信息。
     *
     * @param dto sysRateLimitRule主键
     * @return 热点及熔断规则表详情
     */
    @Operation(summary = "获取详细信息")
    @GetMapping("/get")
    @SaCheckPermission("sys:sentinel:get")
    public SysSentinelRuleOutDto getInfo(@ParameterObject @Validated BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysSentinelRuleService.getById(dto.getId()), SysSentinelRuleOutDto.class);
    }


    /**
     * 分页查询热点及熔断规则表
     *
     * @param dto 分页对象
     * @return 分页对象
     */
    @Operation(summary = " 分页查询热点及熔断规则")
    @GetMapping("/page")
    @SaCheckPermission("sys:sentinel:page")
    public PageResult<SysSentinelRuleOutDto> page(@ParameterObject SysSentinelRulePageDto dto) {
        Page<SysSentinelRuleOutDto> sysRateLimitRuleOutDtoPage = QueryChain.of(SysSentinelRule.class)
                .from(SysSentinelRule.class)
                .eq(SysSentinelRule::getApiUri, dto.getApiUri())
                .eq(SysSentinelRule::getDicStatus, dto.getDicStatus())
                .eq(SysSentinelRule::getDicType, dto.getDicType())
                .eq(SysSentinelRule::getUseLoginToken, dto.getUseLoginToken())
                .orderBy(SysSentinelRule::getUpdateTime)
                .asc()
                .pageAs(Page.of(dto.getPageIndex(), dto.getPageSize()), SysSentinelRuleOutDto.class);
        return new PageResult<>(sysRateLimitRuleOutDtoPage);
    }

    @Operation(summary = "热点及熔断规则刷新")
    @GetMapping("/refresh")
    @SaCheckPermission("sys:sentinel:refresh")
    @OperationLog(moduleName = "热点及熔断管理", operation = OperationLogEnum.CUSTOM, name = "限流刷新")
    public boolean refresh() {
        return true;
    }
}