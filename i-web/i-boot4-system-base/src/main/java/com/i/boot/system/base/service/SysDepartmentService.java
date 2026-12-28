package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysDepartment;
import com.i.boot.system.base.dto.SysDepartmentOutDto;
import com.i.boot.system.base.dto.SysDepartmentPageDto;
import com.i.boot.system.base.dto.SysDepartmentTreeDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_department(部门信息表)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysDepartmentService extends IService<SysDepartment> {

    /**
     * 查询全部部门信息
     *
     * @return
     */
    public List<SysDepartmentOutDto> listDepartment();

    /**
     * 分页查询部门信息
     *
     * @param dto
     * @return
     */
    public PageResult<SysDepartmentOutDto> pageDepartment(SysDepartmentPageDto dto);


    /**
     * 查询部门子部门
     *
     * @param id
     * @return
     */
    public List<SysDepartmentTreeDto> queryDepartmentChildren(Long id);


    /**
     * 查询部门父部门
     *
     * @param id
     * @return
     */
    public List<SysDepartmentTreeDto> queryDepartmentParent(Long id);
}
