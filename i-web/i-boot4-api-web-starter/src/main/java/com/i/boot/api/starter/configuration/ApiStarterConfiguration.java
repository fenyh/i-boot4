package com.i.boot.api.starter.configuration;

import com.i.boot.doc.EnableDoc;
import com.i.boot.http.EnableHttp;
import com.i.boot.system.base.EnableSystemBase;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * @date : Created in 2024/3/21 16:11
 * @description :
 */
@EnableHttp
@EnableDoc
@EnableSystemBase
@MapperScan(value = "com.i.boot.api.starter.mapper")
@Configuration
@ComponentScan(value = {"com.i.boot.api.starter"})
public class ApiStarterConfiguration {
}
