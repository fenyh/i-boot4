package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * date : 2025/11/11 18:12
 * description :
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_data_scope_rule")
@Data
public class SysDataScopeRule extends BaseIdEntity {
    private String key;
    private String tableName;
    private String columnName;
    private String operator;
    private String sql;
    private String value;
    private int sort;
    private Long userOrRoleId;
    private String remark;
}
