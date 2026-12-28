package com.i.boot.web.core.controller;

import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import com.i.boot.web.core.dto.BaseIdDto;
import com.i.boot.web.core.dto.BasePageDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.i.boot.mybatis.pojo.BaseIdEntity;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Objects;

/**
 * @author : hui
 * date : 2024/12/6 16:42
 * description :
 */
public abstract class BaseController<S extends IService<M>, M extends BaseIdEntity, InDto extends BaseIdDto, OutDto extends BaseIdDto, PageDto extends BasePageDto> {

    protected final S service;

    protected BaseController(S service) {
        this.service = service;
    }

    protected abstract Class<M> mEntityClass();

    protected abstract Class<OutDto> outDtoClass();

    protected QueryWrapper pageQueryWrapper() {
        return null;
    }

    // ==================== 通用CRUD方法 ====================

    @Operation(summary = "单表新增")
    @PostMapping("/add")
    public Boolean add(@RequestBody @Validated(ValidatedAddGroup.class) InDto dto) {
        M entity = BeanUtils.toBean(dto, mEntityClass());
        beforeAdd(entity, dto);
        boolean result = service.save(entity);
        afterAdd(entity, dto, result);
        return result;
    }

    @Operation(summary = "单表删除")
    @PostMapping("/del")
    public Boolean del(@RequestBody @Valid BaseValidIdIdDto dto) {
        beforeDelete(dto.getId());
        boolean result = service.removeById(dto.getId());
        afterDelete(dto.getId(), result);
        return result;
    }

    @Operation(summary = "单表修改")
    @PostMapping("/update")
    public Boolean update(@RequestBody @Validated(ValidatedUpdateGroup.class) InDto dto) {
        dto.validId();
        M entity = BeanUtils.toBean(dto, mEntityClass());
        beforeUpdate(entity, dto);
        boolean result = service.updateById(entity);
        afterUpdate(entity, dto, result);
        return result;
    }

    @Operation(summary = "单表查询")
    @GetMapping("/get")
    public OutDto get(@ParameterObject @Valid BaseValidIdIdDto dto) {
        M entity = service.getById(dto.getId());
        OutDto outDto = BeanUtils.toBean(entity, outDtoClass());
        afterGet(outDto, entity);
        return outDto;
    }

    @Operation(summary = "单表分页")
    @GetMapping("/page")
    public PageResult<OutDto> page(@ParameterObject @Valid PageDto dto) {
        QueryWrapper queryWrapper = pageQueryWrapper();
        if (Objects.isNull(queryWrapper)) {
            queryWrapper = QueryWrapper.create()
                    .from(mEntityClass());
        }
        customizePageQuery(queryWrapper, dto);
        Page<OutDto> oPage = service.pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), queryWrapper, outDtoClass());
        afterPageQuery(oPage, dto);
        return new PageResult(oPage);
    }

    // ==================== 批量操作方法 ====================

    @Operation(summary = "批量删除")
    @PostMapping("/batchDel")
    @Transactional
    public Boolean batchDel(@RequestBody @Valid List<BaseValidIdIdDto> dtos) {
        List<Long> ids = dtos.stream().map(BaseValidIdIdDto::getId).collect(java.util.stream.Collectors.toList());
        beforeBatchDelete(ids);
        boolean result = service.removeByIds(ids);
        afterBatchDelete(ids, result);
        return result;
    }

    @Operation(summary = "批量新增")
    @PostMapping("/batchAdd")
    public Boolean batchAdd(@RequestBody @Validated(ValidatedAddGroup.class) List<InDto> dtos) {
        List<M> entities = dtos.stream().map(dto -> BeanUtils.toBean(dto, mEntityClass())).collect(java.util.stream.Collectors.toList());
        beforeBatchAdd(entities, dtos);
        boolean result = service.saveBatch(entities);
        afterBatchAdd(entities, dtos, result);
        return result;
    }

    // ==================== 钩子方法 ====================

    /**
     * 新增前钩子
     */
    protected void beforeAdd(M entity, InDto dto) {
    }

    /**
     * 新增后钩子
     */
    protected void afterAdd(M entity, InDto dto, boolean result) {
    }

    /**
     * 删除前钩子
     */
    protected void beforeDelete(Long id) {
    }

    /**
     * 删除后钩子
     */
    protected void afterDelete(Long id, boolean result) {
    }

    /**
     * 修改前钩子
     */
    protected void beforeUpdate(M entity, InDto dto) {
    }

    /**
     * 修改后钩子
     */
    protected void afterUpdate(M entity, InDto dto, boolean result) {
    }

    /**
     * 查询后钩子
     */
    protected void afterGet(OutDto outDto, M entity) {
    }

    /**
     * 分页查询自定义钩子
     */
    protected void customizePageQuery(QueryWrapper queryWrapper, PageDto dto) {
    }

    /**
     * 分页查询后钩子
     */
    protected void afterPageQuery(Page<OutDto> page, PageDto dto) {
    }

    /**
     * 批量删除前钩子
     */
    protected void beforeBatchDelete(List<Long> ids) {
    }

    /**
     * 批量删除后钩子
     */
    protected void afterBatchDelete(List<Long> ids, boolean result) {
    }

    /**
     * 批量新增前钩子
     */
    protected void beforeBatchAdd(List<M> entities, List<InDto> dtos) {
    }

    /**
     * 批量新增后钩子
     */
    protected void afterBatchAdd(List<M> entities, List<InDto> dtos, boolean result) {
    }
}
