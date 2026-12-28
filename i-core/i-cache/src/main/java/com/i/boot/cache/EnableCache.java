package com.i.boot.cache;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/10 10:41
 * description : 启用缓存服务
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(CacheConfiguration.class)
public @interface EnableCache {
}
