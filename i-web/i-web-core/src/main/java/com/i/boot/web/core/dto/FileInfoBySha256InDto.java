package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 按 SHA256 查询文件输入 DTO
 *
 * @author : hui
 */
@Data
public class FileInfoBySha256InDto {

    @NotEmpty(message = "摘要信息不能为空")
    @Schema(description = "文件的SHA256摘要信息")
    private String messageDigest;

    @NotEmpty(message = "原始文件名不能为空")
    @Schema(description = "原始文件名")
    private String originalFilename;
}
