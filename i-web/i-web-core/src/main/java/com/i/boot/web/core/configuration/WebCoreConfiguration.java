package com.i.boot.web.core.configuration;

import com.i.boot.cache.EnableCache;
import com.i.boot.log.EnableSerialNumberLog;
import com.i.boot.mybatis.annotation.EnableMyBatis;
import com.i.boot.oss.EnableOSS;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author : hui
 * @date : Created in 2024/3/25 09:56
 * @description :
 */
@MapperScan(value = "com.i.boot.web.core.mapper")
@ComponentScan(value = {"com.i.boot.web.core", "com.i.boot.web.core.controller",
        "com.i.boot.web.core.knife4j"})
@Configuration
@EnableAsync
@EnableCache
@EnableMyBatis
@EnableOSS
@EnableSerialNumberLog
public class WebCoreConfiguration {
}
