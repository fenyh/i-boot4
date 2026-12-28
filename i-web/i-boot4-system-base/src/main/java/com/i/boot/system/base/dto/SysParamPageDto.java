package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:44
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysParamPageDto extends BasePageDto {

    @Schema(description = "参数友好名")
    private String paramName;
    /**
     * 参数键名
     */
    @Schema(description = "参数键名")
    private String paramKey;
}
