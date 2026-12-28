package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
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
public class SysRateLimitRulePageDto extends BasePageDto implements Serializable {

    /**
     * 限流交易接口路径
     */
    @Schema(description = "交易接口路径")
    // @NotEmpty(message = "交易接口路径不能为空")
    @Length(max = 255, message = "交易接口路径不能超过255个字符")
    private String apiUri;

    /**
     * 状态字段key
     */
    @Schema(description = "状态字段key")
    // @NotEmpty(message = "状态字段key不能为空")
    @Length(max = 32, message = "状态字段key不能超过32个字符")
    private String dicStatus;


    /**
     * 流控字段key
     */
    @Schema(description = "流控类型，全局：OVERALL，单机：PER_CLIENT")
    // @NotEmpty(message = "流控类型key不能为空")
    @Length(max = 32, message = "流控类型key不能超过32个字符")
    private String dicLimit;


}
