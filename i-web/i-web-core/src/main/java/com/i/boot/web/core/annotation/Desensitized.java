package com.i.boot.web.core.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import tools.jackson.databind.annotation.JsonSerialize;
import com.i.boot.web.core.strategy.DesensitizedJsonSerializer;
import com.i.boot.web.core.strategy.DesensitizedStrategy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author : hui
 * @date : Created in 2022/6/27 16:53
 * @description : 脱敏标注
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = DesensitizedJsonSerializer.class)
public @interface Desensitized {
    //脱敏策略
    DesensitizedStrategy strategy();
}
