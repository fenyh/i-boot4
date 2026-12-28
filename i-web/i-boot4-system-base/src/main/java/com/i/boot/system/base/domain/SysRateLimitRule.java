package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 限流规则表 实体类。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_rate_limit_rule")
@Data
public class SysRateLimitRule extends BaseUpdateTimeEntity implements Serializable {

    /**
     * 限流交易接口路径
     */
    @Column(value = "api_uri")
    private String apiUri;

    /**
     * 限流次数
     */
    @Column(value = "limit_for_period")
    private Integer limitForPeriod;

    /**
     * 限流时间秒
     */
    @Column(value = "limit_refresh_period")
    private Integer limitRefreshPeriod;


    /**
     * 状态字段key
     */
    @Column(value = "dic_status")
    private String dicStatus;


    /**
     * 流控字段key
     */
    @Column(value = "dic_limit")
    private String dicLimit;

    private String message;
}
