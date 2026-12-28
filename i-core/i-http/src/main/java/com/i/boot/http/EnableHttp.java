package com.i.boot.http;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用IHTTP客户端支持
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(value = {HttpConfiguration.class})
public @interface EnableHttp {
}
