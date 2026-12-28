package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 参数配置表
 *
 * @TableName sys_param
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_param")
@Data
public class SysParam extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 参数友好名
     */
    private String paramName;
    /**
     * 参数键名
     */
    private String paramKey;
    /**
     * 参数值
     */
    private String paramValue;
    /**
     * 扩展字段1
     */
    private String extra1;
    /**
     * 扩展字段2
     */
    private String extra2;
    /**
     * 扩展字段3
     */
    private String extra3;
}