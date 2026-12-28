package com.i.boot.excel;

import java.lang.annotation.*;

/**
 * Excel 字段注解
 * 用于标记导入导出字段的表头、校验规则等
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelField {

    /**
     * 表头名称
     */
    String header();

    /**
     * 是否必填
     */
    boolean required() default false;

    /**
     * 字典类型（非空时校验字典值合法性，首版仅判空）
     */
    String dictType() default "";

    /**
     * 日期格式
     */
    String dateFormat() default "yyyy-MM-dd";

    /**
     * 最大长度，-1 表示不限制
     */
    int maxLength() default -1;
}
