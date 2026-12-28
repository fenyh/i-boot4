package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分片上传输入 DTO
 *
 * @author : hui
 */
@Data
public class UploadPartFileInDto {

    @Schema(description = "分片初始化ID")
    @NotNull(message = "分片初始化ID不能为空")
    Long id;

    @Schema(description = "分片序号，从1开始")
    @NotNull(message = "分片序号")
    private Integer partNumber;
}
