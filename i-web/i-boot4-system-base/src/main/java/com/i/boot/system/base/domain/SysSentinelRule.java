package com.i.boot.system.base.domain;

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
@Table(value = "sys_sentinel_rule")
@Data
public class SysSentinelRule extends BaseUpdateTimeEntity implements Serializable {

    /**
     * 限流交易接口路径
     */
    private String apiUri;

    /**
     * 0Thread,1QPS
     */
    private Integer grade;

    /**
     * 次数
     */
    private Integer count;
    /**
     * 时长
     */
    private Integer durationInSec;


    /**
     * 状态字段key
     */
    private String dicStatus;

    /**
     * 提示语
     */
    private String message;

    /**
     * 1HOT热点缓存,2OUT熔断
     */
    private String dicType;

    /**
     * HOT缓存才需要此字段，默认为0false，1是true缓存需要区分用户
     */
    private Integer useLoginToken;
}
