package com.i.boot.web.core.configuration;

import com.i.boot.web.core.controller.SysFileController;
import com.i.boot.web.core.service.impl.SysFileStorageServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件上传自动配置
 * 通过配置项 <code>i-boot.file-upload.enabled</code> 控制是否启用
 * 通过配置项 <code>i-boot.file-upload.url-prefix</code> 控制 URL 前缀
 */
@Configuration
@ConditionalOnProperty(name = "i-boot.file-upload.enabled", havingValue = "true", matchIfMissing = false)
public class FileUploadAutoConfiguration {

    @Bean
    public SysFileStorageServiceImpl sysFileStorageService() {
        return new SysFileStorageServiceImpl();
    }

    @Bean
    public SysFileController sysFileController() {
        return new SysFileController();
    }
}
