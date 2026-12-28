package com.i.boot.log;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用IHTTP客户端支持
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(value = {ULogConfiguration.class})
public @interface EnableSerialNumberLog {
}
