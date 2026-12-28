package com.i.boot.web.core.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import cn.dev33.satoken.stp.StpUtil;
import com.i.boot.web.core.dto.*;
import com.i.boot.web.core.service.SysFileDetailService;
import com.i.boot.web.core.service.impl.SysFileStorageServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件管理 Controller
 * 通过配置 <code>i-boot.file-upload.url-prefix</code> 控制 URL 前缀，
 * admin 端配置为 /sys/admin/file，api 端配置为 /api/file
 *
 * @author : hui
 */
@RestController
@ConditionalOnProperty(name = "i-boot.file-upload.enabled", havingValue = "true")
@RequestMapping("${i-boot.file-upload.url-prefix:/sys/core/file}/")
@Tag(name = "文件管理")
public class SysFileController {

    @jakarta.annotation.Resource
    private SysFileStorageServiceImpl sysFileStorageService;

    @jakarta.annotation.Resource
    private SysFileDetailService sysFileDetailService;

    @Operation(summary = "普通上传")
    @PostMapping("/upload")
    public FileInfoOutDto uploadFile(@Valid @NotNull(message = "文件不能为空") @RequestPart("file") MultipartFile multipartFile) {
        return sysFileStorageService.uploadFile(multipartFile);
    }

    @Operation(summary = "根据SHA256文件摘要查询文件是否上传",
            description = "分片上传需要计算单个摘要拼接在计算一次")
    @GetMapping("/get")
    public FileInfoOutDto getFileInfoBySha256(@Valid @ParameterObject FileInfoBySha256InDto dto) {
        return sysFileStorageService.getFileInfoBySha256(dto);
    }

    @Operation(summary = "文件分页列表")
    @GetMapping("/page")
    public PageResult<SysFileOutDto> pageFiles(@Valid @ParameterObject SysFilePageDto dto) {
        StpUtil.checkLogin();
        return sysFileDetailService.pageFiles(dto);
    }

    @Operation(summary = "文件分片上传初始化,返回唯一编号")
    @GetMapping("/part/upload/init")
    public UploadPartFileInitOutDto uploadPartFileInit(@Valid @ParameterObject UploadPartFileInitInDto dto) {
        return sysFileStorageService.uploadPartFileInit(dto);
    }

    @Operation(summary = "文件分片上传,建议分片5M，太小会报错")
    @PostMapping("/part/upload")
    public void uploadPartFile(@Valid @ParameterObject UploadPartFileInDto dto, @Valid @NotNull(message = "文件不能为空") @RequestPart("file") MultipartFile multipartFile) {
        sysFileStorageService.uploadPartFile(dto, multipartFile);
    }

    @Operation(summary = "文件分片合片")
    @PostMapping("/part/upload/complete")
    public FileInfoOutDto uploadPartFileComplete(@RequestBody @Valid UploadPartFileInitOutDto dto) {
        return sysFileStorageService.uploadPartFileComplete(dto);
    }
}
