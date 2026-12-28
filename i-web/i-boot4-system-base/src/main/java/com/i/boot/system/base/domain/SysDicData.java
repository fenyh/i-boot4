package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 数据字典表
 *
 * @TableName sys_dic_data
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_dic_data")
@Data
public class SysDicData extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 字典类型
     */
    private String dicTypeCode;
    /**
     * 排序
     */
    private Integer firstSort;
    /**
     * 字典显示名
     */
    private String dicName;
    /**
     * 字典值
     */
    private String dicValue;
    /**
     * 是否可用状态(1可用，0不可用)
     */
    private String dicStatus;
}