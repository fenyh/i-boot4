package com.i.boot.admin.starter.mapper;

import com.i.boot.admin.starter.domain.SysRole;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_role(系统角色)】的数据库操作Mapper
 * @createDate 2024-03-30 23:28:34
 * @Entity com.i.boot.admin.starter.domain.SysRole
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {
    /**
     * 查询用户角色列
     *
     * @param userId
     * @return
     */
    @Select("""
            SELECT sr.*
                    FROM sys_role sr
                             LEFT JOIN sys_user_role sur ON sr.ID = sur.role_id
                    WHERE sur.user_id = #{userId}
            """)
    public List<SysRole> getRoleListForUserId(@Param("userId") Long userId);

    /**
     * 查询用户角色权限标识列表
     *
     * @param userId
     * @return
     */
    @Select("""
            SELECT sr.mark
                    FROM sys_role sr
                             LEFT JOIN sys_user_role sur ON sr.ID = sur.role_id
                    WHERE sur.user_id = #{userId}
            """)
    public List<String> getRoleMarkListForUserId(@Param("userId") Long userId);


    /**
     * 查询全部角色标识
     *
     * @return
     */
    @Select("""
             SELECT sr.mark
                    FROM sys_role sr
            """)
    public List<String> getAllRoleMarkList();

}


