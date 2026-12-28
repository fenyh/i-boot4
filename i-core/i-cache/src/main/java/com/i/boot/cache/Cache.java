package com.i.boot.cache;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 抽象缓存接口，定义所有缓存操作方法
 * <p>
 * 设计原则：
 * 1. 统一使用泛型方法，提供类型安全
 * 2. 简化方法签名，减少重载
 * 3. 明确过期时间语义
 *
 * @author : hui
 * @date : Created in 2022/6/22 09:27
 */
public interface Cache {

    // ==================== 基础缓存操作 ====================

    /**
     * 设置字符串缓存（默认 10 分钟）
     *
     * @param key   缓存键
     * @param value 缓存值
     */
    void setString(String key, String value);

    /**
     * 设置字符串缓存（自定义过期时间）
     *
     * @param key         缓存键
     * @param value       缓存值
     * @param timeSeconds 过期时间（秒）
     */
    void setString(String key, String value, Long timeSeconds);

    /**
     * 设置字符串缓存（自定义时长）
     *
     * @param key      缓存键
     * @param value    缓存值
     * @param duration 过期时长
     */
    void setString(String key, String value, Duration duration);

    /**
     * 获取字符串缓存
     *
     * @param key 缓存键
     * @return 缓存值
     */
    String getString(String key);

    // ==================== 对象缓存操作 ====================

    /**
     * 设置对象缓存（默认 10 分钟）
     *
     * @param key   缓存键
     * @param value 缓存对象
     */
    void setObject(String key, Object value);

    /**
     * 设置对象缓存（自定义过期时间）
     *
     * @param key         缓存键
     * @param value       缓存对象
     * @param timeSeconds 过期时间（秒）
     */
    void setObject(String key, Object value, Long timeSeconds);

    /**
     * 设置对象缓存（自定义时长）
     *
     * @param key      缓存键
     * @param value    缓存对象
     * @param duration 过期时长
     */
    void setObject(String key, Object value, Duration duration);

    /**
     * 获取对象缓存
     *
     * @param key 缓存键
     * @return 缓存对象
     */
    Object getObject(String key);

    /**
     * 获取对象缓存（泛型版本）
     *
     * @param key  缓存键
     * @param type 目标类型
     * @param <T>  返回类型
     * @return 缓存对象
     */
    <T> T getObject(String key, Class<T> type);

    // ==================== List 缓存操作 ====================

    /**
     * 设置 List 缓存（覆盖原有数据，默认 10 分钟）
     *
     * @param key   缓存键
     * @param value 列表数据
     * @return 列表大小
     */
    Long setList(String key, List<Object> value);

    /**
     * 设置 List 缓存（覆盖原有数据，自定义过期时间）
     *
     * @param key         缓存键
     * @param value       列表数据
     * @param timeSeconds 过期时间（秒）
     * @return 列表大小
     */
    Long setList(String key, List<Object> value, Long timeSeconds);

    /**
     * 获取 List 缓存
     *
     * @param key 缓存键
     * @return 列表数据
     */
    List<Object> getList(String key);

    // ==================== Hash 缓存操作 ====================

    /**
     * 设置 Hash 缓存（批量设置，默认 10 分钟）
     *
     * @param key 缓存键
     * @param map 哈希数据
     */
    void setHash(String key, Map<String, Object> map);

    /**
     * 设置 Hash 缓存（批量设置，自定义过期时间）
     *
     * @param key         缓存键
     * @param map         哈希数据
     * @param timeSeconds 过期时间（秒）
     */
    void setHash(String key, Map<String, Object> map, Long timeSeconds);

    /**
     * 设置 Hash 字段（单个字段）
     *
     * @param key      缓存键
     * @param mapKey   字段名
     * @param mapValue 字段值
     * @return 操作结果
     */
    Long setHash(String key, String mapKey, Object mapValue);

    /**
     * 设置 Hash 字段（单个字段，自定义过期时间）
     *
     * @param key         缓存键
     * @param mapKey      字段名
     * @param mapValue    字段值
     * @param timeSeconds 过期时间（秒）
     * @return 操作结果
     */
    Long setHash(String key, String mapKey, Object mapValue, Long timeSeconds);

    /**
     * 获取 Hash 所有值
     *
     * @param key 缓存键
     * @return 值列表
     */
    List<Object> getHashValues(String key);

    /**
     * 获取 Hash 单个字段值
     *
     * @param key    缓存键
     * @param mapKey 字段名
     * @return 字段值
     */
    Object getHashValue(String key, String mapKey);

    /**
     * 获取 Hash 所有键
     *
     * @param key 缓存键
     * @return 键集合
     */
    Set<Object> getHashKeys(String key);

    /**
     * 获取整个 Hash 映射
     *
     * @param key 缓存键
     * @return 键值对映射
     */
    Map<Object, Object> getHashMap(String key);

    /**
     * 批量获取 Hash 字段值
     *
     * @param key     缓存键
     * @param mapKeys 字段名列表
     * @return 字段值列表
     */
    List<Object> getHashValues(String key, List<String> mapKeys);

    /**
     * 判断 Hash 字段是否存在
     *
     * @param key    缓存键
     * @param mapKey 字段名
     * @return 是否存在
     */
    Boolean hasHashKey(String key, String mapKey);

    /**
     * 删除 Hash 字段
     *
     * @param key    缓存键
     * @param mapKey 字段名
     * @return 删除的字段数
     */
    Long delMapKey(String key, String mapKey);

    /**
     * 续期
     *
     * @param key        缓存键
     * @param timeSecond 过期时间（秒）
     * @return 操作结果
     */
    Boolean expire(String key, Long timeSecond);

    /**
     * 获取 key 过期时间（秒）
     *
     * @param key 缓存键
     * @return 剩余秒数，-1 表示永不过期，0 表示已过期
     */
    Long getKeyExpiration(String key);

    /**
     * 是否存在 key
     *
     * @param key 缓存键
     * @return 是否存在
     */
    Boolean hasKey(String key);

    /**
     * 删除缓存（不支持 pattern）
     *
     * @param key 缓存键
     * @return 操作结果
     */
    Boolean del(String key);

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键列表
     * @return 删除的数量
     */
    Long del(List<String> keys);

    /**
     * 递增 1
     *
     * @param key 缓存键
     * @return 递增后的值
     */
    Long increment(String key);

    /**
     * 递增并设置过期时间
     *
     * @param key           缓存键
     * @param addAndGet     递增值
     * @param expireSeconds 过期时间（秒）
     * @return 递增后的值
     */
    Long incrementAndExpire(String key, Long addAndGet, Long expireSeconds);

    /**
     * 递减 1
     *
     * @param key 缓存键
     * @return 递减后的值
     */
    Long decrement(String key);

    /**
     * 原子性设置字符串缓存，仅当键不存在时设置
     *
     * @param key         缓存键
     * @param value       缓存值
     * @param timeSeconds 过期时间（秒）
     * @return 是否设置成功
     */
    Boolean setStringIfAbsent(String key, String value, Long timeSeconds);
}