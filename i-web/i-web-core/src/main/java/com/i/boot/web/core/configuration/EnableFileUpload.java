package com.i.boot.web.core.configuration;

import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用文件上传功能
 * 导入 x-file-storage 和文件上传相关的 Bean 注册
 * 通过配置项 <code>i-boot.file-upload.enabled</code> 控制是否启用（默认关闭）
 * 通过配置项 <code>i-boot.file-upload.url-prefix</code> 控制 URL 前缀（默认 /api/file）
 *
 * @author : hui
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@EnableFileStorage
@Import(FileUploadAutoConfiguration.class)
public @interface EnableFileUpload {
}
