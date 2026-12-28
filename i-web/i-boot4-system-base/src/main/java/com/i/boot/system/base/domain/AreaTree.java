package com.i.boot.system.base.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.mybatis.pojo.BaseIdEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @TableName area_tree
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "area_tree")
@Data
public class AreaTree extends BaseIdEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;
    /**
     *
     */
    @JsonProperty("pCode")
    @Column(value = "p_code")
    private Integer parentCode;
    /**
     *
     */
    private String name;
    /**
     *
     */
    private Integer code;
    /**
     *
     */
    private Integer level;

}