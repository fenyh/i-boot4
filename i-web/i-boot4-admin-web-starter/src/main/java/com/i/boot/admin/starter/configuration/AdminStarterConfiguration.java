package com.i.boot.admin.starter.configuration;

import com.i.boot.auth.EnableAuth;
import com.i.boot.captcha.EnableCaptcha;
import com.i.boot.http.EnableHttp;
import com.i.boot.oss.EnableOSS;
import com.i.boot.system.base.EnableSystemBase;
import com.i.boot.web.core.configuration.EnableFileUpload;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * @date : Created in 2024/3/21 16:11
 * @description :
 */
@EnableCaptcha
@EnableAuth
@EnableOSS
@EnableHttp
@EnableFileUpload
@EnableSystemBase
@MapperScan(value = "com.i.boot.admin.starter.mapper")
@Configuration
@ComponentScan(value = "com.i.boot.admin.starter")
public class AdminStarterConfiguration {
}
