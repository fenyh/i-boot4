package com.i.boot.web.core.knife4j;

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
public class WebCoreKnife4jConfiguration {
    @Bean
    public GroupedOpenApi adminPublicApi() {
        return GroupedOpenApi.builder()
                .group("系统公共接口")
                .pathsToMatch("/sys/core/**")
                .addOpenApiMethodFilter(method -> method.isAnnotationPresent(Operation.class))
                .build();
    }
}
