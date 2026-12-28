package com.i.boot.admin.starter.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.i.boot.admin.starter.domain.SysUserRole;
import com.i.boot.admin.starter.mapper.SysUserRoleMapper;
import com.i.boot.admin.starter.service.SysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * @author huii
 * @description 针对表【sys_user_role(系统用户角色关联表)】的数据库操作Service实现
 * @createDate 2024-03-31 09:05:21
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole>
        implements SysUserRoleService {

}




