package com.i.boot.api.starter.annotation;

import java.lang.annotation.*;

/**
 * @author : hui
 * @date : Created in 2023/8/4 09:55
 * @description : 忽略请求头校验，单个开关
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreHeaderPlayback {
}
