package com.i.boot.admin.starter.service;

import com.i.boot.admin.starter.domain.SysRole;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.web.core.dto.BasePageDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_role(系统角色)】的数据库操作Service
 * @createDate 2024-03-30 23:28:34
 */
public interface SysRoleService extends IService<SysRole> {

    public Boolean addRole(RoleMangerInDto dto);

    public Boolean updateRole(RoleMangerInDto dto);

    public Boolean delRole(BaseValidIdIdDto dto);

    public RoleMangerDetailOutDto getRoleInfo(BaseValidIdIdDto dto);

    public PageResult<SysRoleOutDto> pageRoleInfo(SysRolePageDto dto);

    public List<SysRoleOutDto> listRoleInfo();

    public Boolean roleAddUser(RoleAddUserInDto dto);

    public PageResult<SysUserOutDto> roleListUser(BaseValidIdIdDto dto, BasePageDto pageDto);

    /**
     * 查询用户角色
     *
     * @param userId
     * @return
     */
    public List<SysRole> getRoleListForUserId(Long userId);

    /**
     * 查询用户角色
     *
     * @param userId
     * @return
     */
    public List<String> getRoleMarkListForUserId(Long userId);

    public List<String> getAllRoleMarkList();


    public RoleMenuListOutDto getRoleMenuList(BaseValidIdIdDto dto);

    public Boolean addRoleMenuList(AddRoleMenuListInDto dto);
}
