package com.i.boot.admin.starter.knife4j;

import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * @date : Created in 2024/3/29 23:28
 * @description :
 */
@Configuration
public class WebAdminKnife4jConfiguration {
    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("系统模块接口")
                .pathsToMatch("/sys/admin/**")
                .addOpenApiMethodFilter(method -> method.isAnnotationPresent(Operation.class))
                .build();
    }
}
