package com.i.boot.admin.starter.domain;

import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 系统角色
 *
 * @TableName sys_role
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_role")
@Data
public class SysRole extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    private String roleName;
    /**
     * 权限字符标识（common，admin）
     */
    private String mark;
    /**
     * 排序
     */
    private Integer firstSort;

    /**
     * 状态字段value
     */
    private String dicStatus;
    /**
     * 备注
     */
    private String remark;

}