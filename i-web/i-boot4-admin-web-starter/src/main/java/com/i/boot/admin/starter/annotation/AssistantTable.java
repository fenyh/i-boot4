package com.i.boot.admin.starter.annotation;

import java.lang.annotation.*;

/**
 * 声明可按查询接口权限读取的实体或只读视图。额外行权限须由 owner 或视图落实。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface AssistantTable {
    Class<?> value();

    /** 限定为当前登录用户的字段名，留空表示该权限可查看全部行。 */
    String owner() default "";
}
