package com.i.boot.web.core.annotation;

import java.lang.annotation.*;

/**
 * @author : hui
 * @date : Created in 2022/6/23 17:09
 * @description : 忽略统一响应报文注解
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreCommonResult {
}
