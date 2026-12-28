package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/1 17:31
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDicTypeInDto extends BaseIdDto {
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 是否可用状态(1可用，0不可用)
     */
    @Schema(description = "是否可用状态(1可用，0不可用)")
    @NotNull(message = "可用状态不能为空")
    @Length(max = 1, message = "可用状态不能超过1个字符")
    private String dicStatus;
    /**
     * 字典类型编码
     */
    @NotNull(message = "字典类型编码不能为空")
    @Schema(description = "字典类型编码")
    @Length(max = 32, message = "字典类型编码不能超过32个字符")
    private String code;
    /**
     * 字典类型名称
     */
    @NotNull(message = "字典类型不能为空")
    @Schema(description = "字典类型名称")
    @Length(max = 32, message = "字典类型名称不能超过32个字符")
    private String dicName;
    /**
     * 是否系统内置（1是，0不是）
     */
    @NotNull(message = "系统内置不能为空")
    @Schema(description = "是否系统内置（1是，0不是）")
    @Length(max = 1, message = "系统内置不能超过1个字符")
    private String isSystem;
}
