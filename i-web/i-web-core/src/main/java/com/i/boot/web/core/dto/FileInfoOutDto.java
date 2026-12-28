package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 文件信息输出 DTO
 *
 * @author : hui
 */
@Data
public class FileInfoOutDto {

    private String id;
    /**
     * 文件访问地址
     */
    @Schema(description = "文件访问地址")
    private String url;
    /**
     * 文件大小，单位字节
     */
    @Schema(description = "文件大小，单位字节")
    private Long size;
    /**
     * 文件名称
     */
    @Schema(description = "文件名称")
    private String filename;
    /**
     * 原始文件名
     */
    @Schema(description = "原始文件名")
    private String originalFilename;
    /**
     * 哈希信息
     */
    @Schema(description = "哈希信息")
    private String hashInfo;
    /**
     * 上传ID，仅在手动分片上传时使用
     */
    @Schema(description = "上传ID，仅在手动分片上传时使用")
    private String uploadId;
    /**
     * 上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成
     */
    @Schema(description = "上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成")
    private Integer uploadStatus;

    @Schema(description = "创建时间")
    private Date createTime;
}
