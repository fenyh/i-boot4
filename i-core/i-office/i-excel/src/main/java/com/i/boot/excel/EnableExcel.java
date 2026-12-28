package com.i.boot.excel;

import java.lang.annotation.*;

/**
 * 启用 Excel 导入导出
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface EnableExcel {
}
