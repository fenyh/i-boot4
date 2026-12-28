package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:28
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDicTypePageDto extends BasePageDto {

    @Schema(description = "是否可用状态(1可用，0不可用)")
    private String dicStatus;
    /**
     * 字典类型编码
     */
    @Schema(description = "字典类型编码")
    private String code;
    /**
     * 字典类型名称
     */
    @Schema(description = "字典类型名称")
    private String dicName;
    /**
     * 是否系统内置（1是，0不是）
     */
    @Schema(description = "是否系统内置（1是，0不是）")
    private String isSystem;
}
