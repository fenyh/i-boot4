package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;



import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * 参数配置表;
 *
 * @author : http://www.chiner.pro
 * @date : 2024-3-30
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(name = "参数配置表", description = "")
public class SysParamInDto extends BaseIdDto {
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;
    /**
     * 参数友好名
     */
    @Schema(description = "参数友好名")
    @NotNull(message = "参数友好名不能为空")
    @Length(max = 32, message = "参数友好名过长")
    private String paramName;
    /**
     * 参数键名
     */
    @Schema(description = "参数键名")
    @NotNull(message = "参数键名不能为空")
    @Length(max = 32, message = "参数键名过长")
    private String paramKey;
    /**
     * 参数值
     */
    @Schema(description = "参数值")
    @NotNull(message = "参数值不能为空")
    @Length(max = 1024, message = "参数值过长")
    private String paramValue;
    /**
     * 扩展字段1
     */
    @Length(max = 512, message = "扩展字段1过长")
    @Schema(description = "扩展字段1")
    private String extra1;
    /**
     * 扩展字段2
     */
    @Length(max = 512, message = "扩展字段2值过长")
    @Schema(description = "扩展字段2")
    private String extra2;
    /**
     * 扩展字段3
     */
    @Length(max = 512, message = "扩展字段3值过长")
    @Schema(description = "扩展字段3")
    private String extra3;

}