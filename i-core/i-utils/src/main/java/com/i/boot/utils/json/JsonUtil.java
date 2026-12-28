package com.i.boot.utils.json;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigInteger;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Objects;
import java.util.TimeZone;

/**
 * @author : hui
 * date : 2025/3/19 10:19
 * description : JSON工具类
 */
public final class JsonUtil {
    private static final Logger log = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper;

    static {
        SimpleModule simpleModule = new SimpleModule();
        // 将 Long/BigInteger 序列化为字符串，解决前端 JavaScript 精度丢失问题
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
        simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);
        simpleModule.addSerializer(BigInteger.class, ToStringSerializer.instance);
        DateFormat dateFormat = DateUtil.newSimpleFormat("yyyy-MM-dd HH:mm:ss");
        objectMapper = JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(DeserializationFeature.FAIL_ON_UNRESOLVED_OBJECT_IDS)
                .disable(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES)
                .defaultDateFormat(dateFormat)
                .defaultTimeZone(TimeZone.getTimeZone("Asia/Shanghai"))
                .addModule(simpleModule)
                .build();
    }

    // 私有构造方法，防止实例化
    private JsonUtil() {
        throw new AssertionError("工具类不应被实例化");
    }

    /**
     * 对象转JSON字符串
     *
     * @param obj 对象实例
     * @return JSON字符串，转换失败时返回null
     */
    public static <T> String obj2String(T obj) {
        return handleConversion(() -> objectMapper.writeValueAsString(obj), "对象转JSON失败", obj);
    }

    /**
     * 对象转格式化的JSON字符串
     *
     * @param obj 对象实例
     * @return 格式化后的JSON字符串，转换失败时返回null
     */
    public static <T> String obj2StringPretty(T obj) {
        return handleConversion(() -> objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj),
                "对象转格式化JSON失败", obj);
    }

    /**
     * JSON字符串转对象
     *
     * @param str   JSON字符串
     * @param clazz 目标类
     * @return 目标对象，转换失败时返回null
     * @throws IllegalArgumentException 参数不合法时抛出
     */
    public static <T> T string2Obj(String str, Class<T> clazz) {
        if (StrUtil.isEmpty(str)) {
            return null;
        }
        if (clazz == null) {
            throw new IllegalArgumentException("目标类型不能为null");
        }
        return handleConversion(() -> objectMapper.readValue(str, clazz), "JSON转对象失败", str, clazz);
    }

    /**
     * JSON字符串转复杂类型（如集合、泛型）
     *
     * @param str           JSON字符串
     * @param typeReference 类型引用，如new TypeReference<List<String>>(){}
     * @return 目标对象，转换失败时返回null
     */
    public static <T> T string2Obj(String str, TypeReference<T> typeReference) {
        if (StrUtil.isEmpty(str) || typeReference == null) {
            return null;
        }
        return handleConversion(() -> objectMapper.readValue(str, typeReference),
                "JSON转复杂对象失败", str, typeReference);
    }

    /**
     * JSON字符串转集合类型
     *
     * @param str             JSON字符串
     * @param collectionClass 集合类型，如List.class
     * @param elementClasses  元素类型，如String.class
     * @return 集合对象，转换失败时返回null
     */
    public static <T> T string2Obj(String str, Class<?> collectionClass, Class<?>... elementClasses) {
        if (StrUtil.isEmpty(str) || collectionClass == null || elementClasses == null ||
                Arrays.stream(elementClasses).anyMatch(Objects::isNull)) {
            return null;
        }
        JavaType javaType = objectMapper.getTypeFactory().constructParametricType(collectionClass, elementClasses);
        return handleConversion(() -> objectMapper.readValue(str, javaType),
                "JSON转集合失败", str, collectionClass, elementClasses);
    }

    /**
     * 统一处理转换逻辑
     *
     * @param converter 转换函数
     * @param errorMsg  错误消息前缀
     * @param args      日志参数
     * @param <R>       返回值类型
     * @return 转换结果或null
     */
    private static <R> R handleConversion(Converter<R> converter, String errorMsg, Object... args) {
        try {
            return converter.convert();
        } catch (Exception e) {
            log.error("{}，参数：{}", errorMsg, Arrays.toString(args), e);
            return null;
        }
    }

    /**
     * 转换函数接口
     */
    @FunctionalInterface
    private interface Converter<R> {
        R convert() throws Exception;
    }
}
