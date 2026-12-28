package com.i.boot.utils;

import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author hui
 * 使用该类注意要要调用remove方法
 */
public class UContextHolder {

    private static final ThreadLocal<String> CONTEXT_STRING = new TransmittableThreadLocal<String>();

    private static final ThreadLocal<Map<String, String>> CONTEXT_MAP = new TransmittableThreadLocal<Map<String, String>>();

    private UContextHolder() {
    }

    public static String getContextString() {
        return CONTEXT_STRING.get();
    }

    public static void setContextString(String key) {
        CONTEXT_STRING.set(key);
    }

    public static void removeContextString() {
        CONTEXT_STRING.remove();
    }

    public static void setContextMapValue(String key, String value) {
        if (Objects.isNull(CONTEXT_MAP.get())) {
            CONTEXT_MAP.set(new HashMap<>());
        }
        CONTEXT_MAP.get().put(key, value);
    }

    public static Map<String, String> getContextMap() {
        return CONTEXT_MAP.get();
    }

    public static void setContextMap(Map<String, String> map) {
        CONTEXT_MAP.set(map);
    }

    public static String getContextMapValue(String key) {

        if (Objects.isNull(CONTEXT_MAP.get())) {
            return null;
        }

        return CONTEXT_MAP.get().get(key);
    }

    public static void removeContextMapByKey(String key) {
        Map<String, String> map = CONTEXT_MAP.get();
        if (map != null) {
            map.remove(key);
        }
    }

    public static void removeContextMapAll() {
        Map<String, String> map = CONTEXT_MAP.get();
        if (map != null) {
            map.clear();
        }
    }

    /**
     * 清理所有ThreadLocal资源，防止内存泄漏
     * 建议在请求结束时调用
     */
    public static void clearAll() {
        removeContextString();
        Map<String, String> map = CONTEXT_MAP.get();
        if (map != null) {
            map.clear();
        }
        CONTEXT_MAP.remove();
    }
}
