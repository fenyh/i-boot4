package com.i.boot.admin.starter.domain;

import com.i.boot.mybatis.pojo.BaseIdEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 系统角色菜单管理表
 *
 * @TableName sys_role_menu
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_role_menu")
@Data
public class SysRoleMenu extends BaseIdEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 角色id
     */
    private Long roleId;
    /**
     * 菜单id
     */
    private Long menuId;
}