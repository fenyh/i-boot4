package com.i.boot.admin.starter.service;

import com.mybatisflex.core.service.IService;
import com.i.boot.admin.starter.domain.SysMenu;
import com.i.boot.admin.starter.dto.SysMenuOutDto;
import com.i.boot.admin.starter.dto.SysMenuPageDto;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_menu(菜单)】的数据库操作Service
 * @createDate 2024-03-30 23:28:34
 */
public interface SysMenuService extends IService<SysMenu> {

    public List<SysMenuOutDto> listMenu(SysMenuPageDto dto);

    /**
     * 查询用户菜单
     *
     * @param userId
     * @return
     */
    public List<SysMenuOutDto> queryMenuListForUserId(Long userId);

    /**
     * 查询用户菜单权限
     *
     * @param userId
     * @return
     */
    public List<String> queryMenuPermissionMarkListForUserId(Long userId);

    /**
     * 查询全部权限
     *
     * @return
     */
    public List<String> queryAllMenuPermissionMarkList();

    /**
     * 删除菜单及子菜单
     *
     * @param id
     */
    public Boolean deleteChildMenuById(Long id);
}
