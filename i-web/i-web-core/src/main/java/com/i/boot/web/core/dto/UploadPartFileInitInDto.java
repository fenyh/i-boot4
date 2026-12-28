package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分片上传初始化输入 DTO
 *
 * @author : hui
 */
@Data
public class UploadPartFileInitInDto {

    @Schema(description = "原始文件名,带后缀")
    @NotNull(message = "原始文件名不能为空")
    private String originalFilename;
}
