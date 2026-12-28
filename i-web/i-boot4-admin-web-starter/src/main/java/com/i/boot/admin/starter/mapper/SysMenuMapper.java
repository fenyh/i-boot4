package com.i.boot.admin.starter.mapper;

import com.i.boot.admin.starter.domain.SysMenu;
import com.i.boot.admin.starter.dto.SysMenuOutDto;
import com.i.boot.admin.starter.dto.SysMenuPageDto;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_menu(菜单)】的数据库操作Mapper
 * @createDate 2024-03-30 23:28:34
 * @Entity com.i.boot.admin.starter.domain.SysMenu
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {
    /**
     * 查询用户菜单
     *
     * @param userId
     * @return
     */
    @Select("""
            SELECT distinct sm.id, sm.p_id as parent_id, sm.remark, sm.create_time, sm.update_time,
                    sm.menu_name, sm.pic, sm.first_sort, sm.permission_mark, sm.module_path,
                    sm.dic_status, sm.dic_type, sm.dic_outer, sm.dic_show, sm.outer_url
                    from sys_menu sm
                             LEFT JOIN sys_role_menu srm on sm.id = srm.menu_id
                             LEFT JOIN sys_user_role sur on sur.role_id = srm.role_id
                    where sur.user_id = #{userId}
                      and sm.dic_status = '1'
            """)
    public List<SysMenu> queryMenuListForUserId(Long userId);

    /**
     * 查询用户菜单权限
     *
     * @param userId
     * @return
     */
    @Select("""
            SELECT distinct sm.permission_mark
                    from sys_menu sm
                             LEFT JOIN sys_role_menu srm on sm.id = srm.menu_id
                             LEFT JOIN sys_user_role sur on sur.role_id = srm.role_id
                    where sur.user_id = #{userId}
                      and sm.dic_status = '1'
            """)
    public List<String> queryMenuPermissionMarkListForUserId(Long userId);


    @Select("""
             SELECT distinct sm.permission_mark
                    from sys_menu sm
                    where sm.dic_status = '1'
            """)
    public List<String> queryAllMenuPermissionMarkList();


    @Select("""
            <script>
                WITH RECURSIVE listMenu AS (
                    SELECT id,p_id as parent_id,remark,create_time,update_time,menu_name,pic,first_sort,permission_mark,module_path,dic_status,dic_type,dic_outer,dic_show,outer_url
                    FROM sys_menu
                    <where>
                       <if test='menuName!=null and menuName!= "" '>
                         and  menu_name like concat('%',#{menuName},'%')
                       </if>
                       <if test='dicStatus!=null and dicStatus!="" '>
                         and dic_status = #{dicStatus}
                       </if>
                    </where>
                    UNION ALL
                    SELECT t.id,t.p_id as parent_id ,t.remark,t.create_time,t.update_time,t.menu_name,t.pic,t.first_sort,t.permission_mark,t.module_path,t.dic_status,t.dic_type,t.dic_outer,t.dic_show,t.outer_url
                    FROM sys_menu t
                    INNER JOIN listMenu ON t.id = listMenu.parent_id
                )
                SELECT * FROM listMenu;
            </script>
            """)
    public List<SysMenuOutDto> listMenu(SysMenuPageDto dto);

    @Delete("""
            WITH RECURSIVE to_delete AS (
              SELECT id
              FROM sys_menu
              WHERE id = #{id} 
              UNION ALL
              SELECT child.id
              FROM sys_menu child
              INNER JOIN to_delete parent ON child.p_id = parent.id
            )
            DELETE FROM sys_menu WHERE id IN (SELECT id FROM to_delete);
            """)
    public int deleteChildMenuById(@Param("id") Long id);

    @Delete("""
            WITH RECURSIVE to_delete AS (
              SELECT id FROM sys_menu WHERE id = #{id}
              UNION ALL
              SELECT child.id
              FROM sys_menu child
              INNER JOIN to_delete parent ON child.p_id = parent.id
            )
            DELETE FROM sys_role_menu WHERE menu_id IN (SELECT id FROM to_delete)
            """)
    int deleteRoleMenuByMenuTreeId(@Param("id") Long id);
}


