package com.i.boot.web.core.configuration;


import cn.hutool.core.date.DateUtil;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigInteger;
import java.text.DateFormat;
import java.util.TimeZone;


/**
 * @author : hui
 * @date : Created in 2024/3/24 22:30
 * @description :
 */
@Configuration
public class JacksonConfiguration {

    @Bean
    public JsonMapperBuilderCustomizer jsonMapperBuilderCustomizer() {
        SimpleModule simpleModule = new SimpleModule();
        // 将 Long/BigInteger 序列化为字符串，解决前端 JavaScript 精度丢失问题
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);
        simpleModule.addSerializer(BigInteger.class, ToStringSerializer.instance);

        return builder -> {
            // 添加 LocalDateTime 的序列化与反序列化
            DateFormat dateFormat = DateUtil.newSimpleFormat("yyyy-MM-dd HH:mm:ss");
            builder.enable(SerializationFeature.INDENT_OUTPUT)
                    .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                    .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .disable(DeserializationFeature.FAIL_ON_UNRESOLVED_OBJECT_IDS)
                    .disable(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES)
                    .defaultDateFormat(dateFormat)
                    .defaultTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
                    .addModule(simpleModule);
        };
    }
}
