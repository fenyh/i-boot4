package com.i.boot.template;

import org.beetl.ext.spring6.EnableBeetl;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用规则引擎
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@EnableBeetl
public @interface EnableTemplate {
}
