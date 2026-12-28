package com.i.boot.sms;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用SMS模块
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import({MailProperties.class, MailConfiguration.class})
@interface EnableSms {
}
