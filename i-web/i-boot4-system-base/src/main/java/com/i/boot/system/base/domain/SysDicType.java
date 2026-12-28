package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 字典类型
 *
 * @TableName sys_dic_type
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_dic_type")
@Data
public class SysDicType extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否可用状态(1可用，0不可用)
     */
    private String dicStatus;

    private String dicName;
    /**
     * 字典编码
     */
    private String code;
    /**
     * 是否系统内置（1是，0不是）
     */
    private String isSystem;
}