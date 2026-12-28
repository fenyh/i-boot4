package com.i.boot.web.core.strategy;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import com.i.boot.web.core.annotation.Desensitized;

import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/27 16:55
 * @description : 脱敏方法，Json序列化的时候执行脱敏逻辑（适配 Jackson 3 / tools.jackson）
 */
public class DesensitizedJsonSerializer extends ValueSerializer<String> {

    private DesensitizedStrategy strategy;

    @Override
    public void serialize(String s, JsonGenerator jsonGenerator, SerializationContext serializerProvider) throws JacksonException {
        jsonGenerator.writeString(strategy.desensitizer().apply(s));
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext serializerProvider, BeanProperty beanProperty) throws JacksonException {
        Desensitized annotation = beanProperty.getAnnotation(Desensitized.class);
        if (Objects.nonNull(annotation) && Objects.equals(String.class, beanProperty.getType().getRawClass())) {
            this.strategy = annotation.strategy();
            return this;
        }
        return serializerProvider.findValueSerializer(beanProperty.getType());
    }
}
