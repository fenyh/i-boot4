package com.i.boot.api.starter.knife4j;

import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * @date : Created in 2024/3/28 16:06
 * @description :
 */
@Configuration
public class WebApiStarterKnife4jConfiguration {

    @Bean
    public GroupedOpenApi appBaseApi() {
        return GroupedOpenApi.builder()
                .group("API基础接口")
                .pathsToMatch("/app/base/**")
                .addOpenApiMethodFilter(method -> method.isAnnotationPresent(Operation.class))
                .build();
    }
}
