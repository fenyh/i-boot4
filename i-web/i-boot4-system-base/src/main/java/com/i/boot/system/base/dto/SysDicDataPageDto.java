package com.i.boot.system.base.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:32
 * @description :
 */
@Data
public class SysDicDataPageDto {

    @Schema(description = "字典类型")
    @NotEmpty(message = "字典类型不能为空")
    private String dicTypeCode;

    /**
     * 字典显示名
     */
    @Schema(description = "字典显示名")
    private String dicName;

    /**
     * 是否可用状态(1可用，0不可用)
     */
    @Schema(description = "是否可用状态(1可用，0不可用)")
    private String dicStatus;
}
