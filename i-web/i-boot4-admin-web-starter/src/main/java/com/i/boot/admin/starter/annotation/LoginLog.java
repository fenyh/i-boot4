package com.i.boot.admin.starter.annotation;

import com.i.boot.web.core.constant.LoginLogEnum;

import java.lang.annotation.*;

/**
 * @author : hui
 * @date : Created in 2022/7/4 23:21
 * @description : 登录日志标识
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LoginLog {

    LoginLogEnum operation() default LoginLogEnum.LOGIN;
}
