package com.i.boot.oss;

import org.dromara.x.file.storage.spring.EnableFileStorage;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用IOSS对象存储支持
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@EnableFileStorage
public @interface EnableOSS {
}