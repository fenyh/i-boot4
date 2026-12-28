package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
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
public class SysSentinelRulePageDto extends BasePageDto implements Serializable {

    /**
     * 限流交易接口路径
     */
    @Schema(description = "交易接口路径")
    //@NotEmpty(message = "交易接口路径不能为空")
    @Length(max = 255, message = "交易接口路径不能超过255个字符")
    private String apiUri;

    /**
     * 流控字段key
     */
    @Schema(description = "状态字段key")
    //@NotEmpty(message = "状态字段key不能为空")
    @Length(max = 32, message = "状态字段key不能超过32个字符")
    private String dicStatus;

    /**
     * 1HOT热点缓存,2OUT熔断
     */
    @Schema(description = "HOT：热点缓存,OUT：熔断")
    //@NotNull(message = "类型不能为空")
    @Length(max = 32, message = "类型不能超过32个字符")
    private String dicType;

    /**
     * HOT缓存才需要此字段，默认为0false，1是true缓存需要区分用户
     */
    @Schema(description = "HOT缓存才需要此字段，默认为0，1是标识HOT缓存需要区分用户")
    @Max(value = Integer.MAX_VALUE, message = "HOT缓存才需要此字段不能超过int最大值")
    private Integer useLoginToken;

}
