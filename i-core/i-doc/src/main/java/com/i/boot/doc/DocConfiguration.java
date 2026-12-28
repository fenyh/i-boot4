package com.i.boot.doc;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * date : 2026/2/10 17:00
 * description :
 */
@Configuration
@ComponentScan(basePackages = "com.i.boot.doc")
public class DocConfiguration {
    @Bean
    public OpenAPI selfOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("i-boot4 文档")
                .description("i-boot4 框架接口文档")
                .version("v1.0.0")
                .license(new License()
                        .name("Apache 2.0")
                        .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
