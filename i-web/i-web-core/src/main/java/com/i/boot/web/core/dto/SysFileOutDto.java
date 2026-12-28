package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class SysFileOutDto extends BaseIdDto {

    @Schema(description = "原始文件名")
    private String originalFilename;

    @Schema(description = "文件大小，单位字节")
    private Long size;

    @Schema(description = "文件访问地址")
    private String url;

    @Schema(description = "创建时间")
    private Date createTime;
}
