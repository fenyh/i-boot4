package com.i.boot.admin.starter.domain;

import com.i.boot.mybatis.pojo.BaseIdEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 系统用户角色关联表
 *
 * @TableName sys_user_role
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_user_role")
@Data
public class SysUserRole extends BaseIdEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 角色id
     */
    private Long roleId;
    /**
     * 用户id
     */
    private Long userId;
}