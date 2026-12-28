package com.i.boot.doc;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/10 17:00
 * description :
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(value = {DocConfiguration.class})
public @interface EnableDoc {
}
