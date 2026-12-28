package com.i.boot.system.base;

import com.i.boot.system.base.SystemBaseConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 启用系统基础业务域（Sys* 实体、Mapper、Service）
 *
 * @author : hui
 * date : 2026/8/23
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(SystemBaseConfiguration.class)
public @interface EnableSystemBase {
}
