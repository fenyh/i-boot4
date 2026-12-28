package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

/**
 * 热点及熔断配置 实体类。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysSentinelRuleInDto extends BaseIdDto implements Serializable {

    /**
     * 限流交易接口路径
     */
    @Schema(description = "交易接口路径")
    @NotEmpty(message = "交易接口路径不能为空")
    @Length(max = 255, message = "交易接口路径不能超过255个字符")
    private String apiUri;

    /**
     * 限流次数
     */
    @Schema(description = "判断策略策略0：Thread,1：QPS，默认为1")
    @NotNull(message = "限制策略不能为空")
    @Max(value = Integer.MAX_VALUE, message = "判断策略不能超过int最大值")
    private Integer grade;

    /**
     * 限流时间秒
     */
    @Schema(description = "阈值次数")
    @NotNull(message = "阈值次数不能为空")
    @Max(value = Integer.MAX_VALUE, message = "阈值次数不能超过int最大值")
    private Integer count;


    /**
     * 状态字段key
     */
    @Schema(description = "只热点生效，单位s，默认为1s")
    //@NotNull(message = "时长不能为空")
    @Max(value = Integer.MAX_VALUE, message = "时长不能超过int最大值")
    private Integer durationInSec = 1;


    /**
     * 流控字段key
     */
    @Schema(description = "状态字段key")
    @NotEmpty(message = "状态字段key不能为空")
    @Length(max = 32, message = "状态字段key不能超过32个字符")
    private String dicStatus;
    /**
     * 提示语
     */
    @Schema(description = "熔断提示语，不填则使用默认")
    @Length(max = 255, message = "流控提示语不能超过255个字符")
    private String message;

    /**
     * 1HOT热点缓存,2OUT熔断
     */
    @Schema(description = "HOT：热点缓存,OUT：熔断")
    @NotNull(message = "类型不能为空")
    @Length(max = 32, message = "类型不能超过32个字符")
    private String dicType;

    /**
     * HOT缓存才需要此字段，默认为0false，1是true缓存需要区分用户
     */
    @Schema(description = "HOT缓存才需要此字段，默认为0，1是标识HOT缓存需要区分用户")
    @Max(value = Integer.MAX_VALUE, message = "HOT缓存才需要此字段不能超过int最大值")
    private Integer useLoginToken;

}
