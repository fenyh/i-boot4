package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.dto.SysRateLimitRuleInDto;
import com.i.boot.admin.starter.dto.SysRateLimitRuleOutDto;
import com.i.boot.admin.starter.dto.SysRateLimitRulePageDto;
import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.system.base.domain.SysRateLimitRule;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.service.SysRateLimitRuleService;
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
 * 限流规则表 控制层。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@Tag(name = "限流规则配置管理")
@SaCheckRole(value = {"admin"})
@RestController
@RequestMapping("/sys/admin/rate/limit/rule")
public class SysRateLimitRuleController {

    @Resource
    private SysRateLimitRuleService sysRateLimitRuleService;

    /**
     * 添加 限流规则表
     *
     * @param dto 限流规则表
     * @return {@code true} 添加成功，{@code false} 添加失败
     */
    @Operation(summary = "添加限流规则")
    @PostMapping("/add")
    @SaCheckPermission("sys:rate:limit:add")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.ADD)
    public boolean add(@RequestBody @Validated(ValidatedAddGroup.class) SysRateLimitRuleInDto dto) {
        return sysRateLimitRuleService.save(BeanUtils.toBean(dto, SysRateLimitRule.class));
    }


    /**
     * 根据主键删除限流规则表
     *
     * @param dto 主键
     * @return {@code true} 删除成功，{@code false} 删除失败
     */
    @Operation(summary = "根据主键删除限流规则")
    @PostMapping("/del")
    @SaCheckPermission("sys:rate:limit:del")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.DEL)
    public boolean remove(@RequestBody @Validated BaseValidIdIdDto dto) {
        return sysRateLimitRuleService.removeById(dto.getId());
    }


    /**
     * 根据主键更新限流规则表
     *
     * @param dto 限流规则表
     * @return {@code true} 更新成功，{@code false} 更新失败
     */
    @Operation(summary = "更新限流规则")
    @PostMapping("/update")
    @SaCheckPermission("sys:rate:limit:update")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.UPDATE)
    public boolean update(@RequestBody SysRateLimitRuleInDto dto) {
        dto.validId();
        return sysRateLimitRuleService.updateById(BeanUtils.toBean(dto, SysRateLimitRule.class));
    }


    /**
     * 根据限流规则表主键获取详细信息。
     *
     * @param dto sysRateLimitRule主键
     * @return 限流规则表详情
     */
    @Operation(summary = "获取详细信息")
    @GetMapping("/get")
    @SaCheckPermission("sys:rate:limit:get")
    public SysRateLimitRuleOutDto getInfo(@ParameterObject @Validated BaseValidIdIdDto dto) {
        return BeanUtils.toBean(sysRateLimitRuleService.getById(dto.getId()), SysRateLimitRuleOutDto.class);
    }


    /**
     * 分页查询限流规则表
     *
     * @param dto 分页对象
     * @return 分页对象
     */
    @Operation(summary = " 分页查询限流规则")
    @GetMapping("/page")
    @SaCheckPermission("sys:rate:limit:page")
    public PageResult<SysRateLimitRuleOutDto> page(@ParameterObject SysRateLimitRulePageDto dto) {
        Page<SysRateLimitRuleOutDto> sysRateLimitRuleOutDtoPage = QueryChain.of(SysRateLimitRule.class)
                .from(SysRateLimitRule.class)
                .eq(SysRateLimitRule::getApiUri, dto.getApiUri())
                .eq(SysRateLimitRule::getDicStatus, dto.getDicStatus())
                .eq(SysRateLimitRule::getDicLimit, dto.getDicLimit())
                .orderBy(SysRateLimitRule::getUpdateTime)
                .asc()
                .pageAs(Page.of(dto.getPageIndex(), dto.getPageSize()), SysRateLimitRuleOutDto.class);
        return new PageResult<>(sysRateLimitRuleOutDtoPage);
    }

    @Operation(summary = "流控刷新")
    @GetMapping("/refresh")
    @SaCheckPermission("sys:rate:limit:refresh")
    @OperationLog(moduleName = "流控管理", operation = OperationLogEnum.CUSTOM, name = "刷新流控配置")
    public boolean refresh() {
        return true;
    }
}