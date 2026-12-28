package com.i.boot.admin.starter.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 限流规则表 实体类。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysRateLimitRuleOutDto extends SysRateLimitRuleInDto implements Serializable {


    private Date createTime;

    private Date updateTime;
}
