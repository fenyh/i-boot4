package com.i.boot.admin.starter.configuration;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.convert.Convert;
import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.service.SysMenuService;
import com.i.boot.admin.starter.service.SysRoleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/3/31 00:14
 * @description :
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Resource
    private SysRoleService sysRoleService;

    @Resource
    private SysMenuService sysMenuService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = Convert.toLong(loginId);
        return Objects.equals(RoleTypeConstant.ADMIN.getUserId(), userId)
                ? sysMenuService.queryAllMenuPermissionMarkList()
                : sysMenuService.queryMenuPermissionMarkListForUserId(userId);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Convert.toLong(loginId);
        return Objects.equals(RoleTypeConstant.ADMIN.getUserId(), userId)
                ? sysRoleService.getAllRoleMarkList()
                : sysRoleService.getRoleMarkListForUserId(userId);
    }
}
