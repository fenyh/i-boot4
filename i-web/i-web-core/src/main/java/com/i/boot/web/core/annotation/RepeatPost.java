package com.i.boot.web.core.annotation;

import java.lang.annotation.*;

/**
 * @author : hui
 * @date : Created in 2023/5/31 11:37
 * @description :
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatPost {

    /**
     * 默认10s
     *
     * @return 有效期
     */
    long time() default 10L;

    String message() default "请勿重复提交";
}
