package com.i.boot.mybatis.annotation;

import com.i.boot.mybatis.MyBatisFlexConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author : hui
 * date : 2026/2/2 15:20
 * description : 启用MyBatis-Flex
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Import(MyBatisFlexConfiguration.class)
public @interface EnableMyBatis {
}
