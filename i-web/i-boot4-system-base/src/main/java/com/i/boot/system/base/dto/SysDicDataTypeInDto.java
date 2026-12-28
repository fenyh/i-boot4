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
public class SysDicDataTypeInDto {

    @Schema(description = "字典类型")
    @NotEmpty(message = "字典类型不能为空")
    private String dicTypeCode;

}
