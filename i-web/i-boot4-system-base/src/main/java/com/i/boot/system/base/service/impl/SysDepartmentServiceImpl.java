package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysDepartment;
import com.i.boot.system.base.dto.SysDepartmentOutDto;
import com.i.boot.system.base.dto.SysDepartmentPageDto;
import com.i.boot.system.base.dto.SysDepartmentTreeDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysDepartmentMapper;
import com.i.boot.system.base.service.SysDepartmentService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_department(部门信息表)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysDepartmentServiceImpl extends ServiceImpl<SysDepartmentMapper, SysDepartment>
        implements SysDepartmentService {

    @Override
    public List<SysDepartmentOutDto> listDepartment() {
        return BeanUtils.toList(this.queryChain().eq(SysDepartment::getDicStatus, StatusEnum.AVAILABLE.getCode())
                .orderBy(SysDepartment::getFirstSort, false)
                .list(), SysDepartmentOutDto.class);
    }

    @Override
    public PageResult<SysDepartmentOutDto> pageDepartment(SysDepartmentPageDto dto) {
        Page<SysDepartmentOutDto> page = this.queryChain().like(SysDepartment::getDepartmentName, dto.getDepartmentName(), StrUtil.isNotBlank(dto.getDepartmentName()))
                .from(SysDepartment.class)
                .eq(SysDepartment::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .orderBy(SysDepartment::getFirstSort, true)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysDepartmentOutDto.class);
        return new PageResult<>(page);
    }

    @Override
    public List<SysDepartmentTreeDto> queryDepartmentChildren(Long id) {
        return this.mapper.queryDepartmentChildren(id);
    }

    @Override
    public List<SysDepartmentTreeDto> queryDepartmentParent(Long id) {
        return this.mapper.queryDepartmentParent(id);
    }
}




