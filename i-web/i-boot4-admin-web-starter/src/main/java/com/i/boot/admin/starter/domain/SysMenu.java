package com.i.boot.admin.starter.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 菜单
 *
 * @TableName sys_menu
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_menu")
@Data
public class SysMenu extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 父id
     */
    @JsonProperty("pId")
    @Column(value = "p_id")
    private Long parentId = 0L;
    /**
     * 备注
     */
    private String remark;
    /**
     * 菜单名称
     */
    private String menuName;
    /**
     * 菜单图标
     */
    private String pic;
    /**
     * 排序
     */
    private Integer firstSort;
    /**
     * 权限标识
     */
    private String permissionMark;
    /**
     * 组件路径
     */
    private String modulePath;
    /**
     * 状态字段value
     */
    private String dicStatus;
    /**
     * 类型字段value(菜单类型（C目录，M菜单，B按钮）)
     */
    private String dicType;
    /**
     * 是否外链(1是，0不是)
     */
    private String dicOuter;
    /**
     * 显示字典（1显示，0隐藏）
     */
    private String dicShow;

    private String outerUrl;
}