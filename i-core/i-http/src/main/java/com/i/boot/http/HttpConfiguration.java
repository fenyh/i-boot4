package com.i.boot.http;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

/**
 * @author : hui
 * date : 2026/2/10 10:02
 * description :
 */
@Configuration
@EnableConfigurationProperties(HttpProperties.class)
@ComponentScan(basePackages = "com.i.boot.http")
@Slf4j
public class HttpConfiguration {

    @Resource
    private HttpProperties httpProperties;

    @Bean
    public HttpService iHttpService(
            @Qualifier("forestHttpService") Optional<HttpService> forestOpt,
            @Qualifier("hutoolHttpService") Optional<HttpService> hutoolOpt) {
        // 获取客户端配置，避免空指针异常
        String clientType = httpProperties.getClient();

        // 根据配置选择客户端实现
        if (clientType != null && HttpProperties.CLIENT_HUTOOL.equalsIgnoreCase(clientType)) {
            if (hutoolOpt.isPresent()) {
                log.info("Using Hutool HTTP client implementation.");
                return hutoolOpt.get();
            } else {
                log.warn("Hutool HTTP client is configured but not available, falling back to Forest.");
                return forestOpt.orElseThrow(() -> new RuntimeException("No HTTP client implementation available"));
            }
        } else {
            if (forestOpt.isPresent()) {
                log.info("Using Forest HTTP client implementation.");
                return forestOpt.get();
            } else {
                log.warn("Forest HTTP client is not available, falling back to Hutool.");
                return hutoolOpt.orElseThrow(() -> new RuntimeException("No HTTP client implementation available"));
            }
        }
    }
}