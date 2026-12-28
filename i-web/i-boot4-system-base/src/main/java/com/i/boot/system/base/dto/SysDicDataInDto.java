package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/1 18:21
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDicDataInDto extends BaseIdDto {

    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 字典类型
     */
    @Schema(description = "字典类型")
    @Length(max = 32, message = "字典类型不能超过32个字符")
    private String dicTypeCode;
    /**
     * 排序
     */
    @Schema(description = "排序")
    @Max(value = Integer.MAX_VALUE, message = "排序不能超过int最大值")
    private Integer firstSort;
    /**
     * 字典显示名
     */
    @Schema(description = "字典显示名")
    @Length(max = 32, message = "字典显示名不能超过32个字符")
    private String dicName;
    /**
     * 字典值
     */
    @Schema(description = "字典值")
    @Length(max = 32, message = "字典值不能超过32个字符")
    private String dicValue;
    /**
     * 是否可用状态(1可用，0不可用)
     */
    @Schema(description = "是否可用状态(1可用，0不可用)")
    @Length(max = 1, message = "是否可用状态(1可用，0不可用)不能超过1个字符")
    private String dicStatus;
}
