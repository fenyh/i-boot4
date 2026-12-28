package com.i.boot.system.base.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 部门信息表
 *
 * @TableName sys_department
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_department")
@Data
public class SysDepartment extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 上级部门id(顶级部门为0)
     */
    @JsonProperty("pId")
    @Column(value = "p_id")
    private Long parentId = 0L;
    /**
     * 部门名称
     */
    private String departmentName;
    /**
     * 排序
     */
    private Integer firstSort;
    /**
     * 负责人
     */
    private String departmentHeadName;
    /**
     * 联系电话
     */
    private String departmentHeadPhone;
    /**
     * 邮箱
     */
    private String departmentHeadMail;

    /**
     * 状态字段value
     */
    private String dicStatus;
}