package com.i.boot.admin.starter.annotation;

import com.i.boot.web.core.constant.OperationLogEnum;

import java.lang.annotation.*;

/**
 * @author : hui
 * @date : Created in 2022/7/4 23:22
 * @description : 操作日志标识
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {
    /**
     * 操作枚举
     */
    OperationLogEnum operation() default OperationLogEnum.QUERY;

    /**
     * OperationLogEnum.CUSTOM 自定义的时候，填写
     *
     * @return
     */
    String name() default "";

    /**
     * 模块名称
     *
     * @return
     */
    String moduleName() default "系统管理";
}
