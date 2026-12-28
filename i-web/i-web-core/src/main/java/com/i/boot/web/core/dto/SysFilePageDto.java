package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件分页查询参数。
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysFilePageDto extends BasePageDto {

    @Schema(description = "原始文件名")
    private String originalFilename;
}
