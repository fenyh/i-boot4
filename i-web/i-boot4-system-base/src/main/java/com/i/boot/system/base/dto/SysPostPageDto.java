package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:17
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysPostPageDto extends BasePageDto {

    @Schema(description = "岗位名称")
    private String postName;
    /**
     * 岗位编码
     */
    @Schema(description = "岗位编码")
    private String code;

    @Schema(description = "状态字段value")
    private String dicStatus;
}
