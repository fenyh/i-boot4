package com.i.boot.auth;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/10 10:41
 * description : 启用图形验证码
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(AuthConfiguration.class)
public @interface EnableAuth {
}
