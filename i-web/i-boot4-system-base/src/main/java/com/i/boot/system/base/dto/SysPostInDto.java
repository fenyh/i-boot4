package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/2 14:38
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysPostInDto extends BaseIdDto {

    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 岗位名称
     */
    @Schema(description = "岗位名称")
    @NotEmpty(message = "岗位名称不能为空")
    @Length(max = 64, message = "岗位名称不能超过64个字符")
    private String postName;
    /**
     * 岗位编码
     */
    @Schema(description = "岗位编码")
    @NotEmpty(message = "岗位编码不能为空")
    @Length(max = 64, message = "岗位编码不能超过64个字符")
    private String code;
    /**
     * 岗位排序
     */
    @Schema(description = "岗位排序")
    @Max(value = Integer.MAX_VALUE, message = "排序不能超过int最大值")
    private Integer firstSort;

    /**
     * 状态字段value
     */
    @Schema(description = "状态字段value")
    @NotEmpty(message = "状态字段value不能为空")
    @Length(max = 32, message = "状态字段value不能超过32个字符")
    private String dicStatus;
}
