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
 * 限流规则表 实体类。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysRateLimitRuleInDto extends BaseIdDto implements Serializable {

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
    @Schema(description = "限流次数")
    @NotNull(message = "限流次数不能为空")
    @Max(value = Integer.MAX_VALUE, message = "限流次数不能超过int最大值")
    private Integer limitForPeriod;

    /**
     * 限流时间秒
     */
    @Schema(description = "限流时间秒")
    @NotNull(message = "限流时间秒不能为空")
    @Max(value = Integer.MAX_VALUE, message = "限流时间秒不能超过int最大值")
    private Integer limitRefreshPeriod;


    /**
     * 状态字段key
     */
    @Schema(description = "状态字段key")
    @NotEmpty(message = "状态字段key不能为空")
    @Length(max = 32, message = "状态字段key不能超过32个字符")
    private String dicStatus;


    /**
     * 流控字段key
     */
    @Schema(description = "流控类型，全局：OVERALL，单机：PER_CLIENT")
    @NotEmpty(message = "流控类型key不能为空")
    @Length(max = 32, message = "流控类型key不能超过32个字符")
    private String dicLimit;

    @Schema(description = "流控提示语")
    @Length(max = 255, message = "流控提示语不能超过255个字符")
    private String message;

}
