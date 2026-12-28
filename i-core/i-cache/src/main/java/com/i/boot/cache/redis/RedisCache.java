package com.i.boot.cache.redis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import com.i.boot.cache.Cache;
import com.i.boot.cache.CacheConstant;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

/**
 * @author : hui
 * @date : Created in 2022/6/22 09:27
 * @description :
 */
@Slf4j
public class RedisCache implements Cache {

    /**
     * 指定递增值，指定过期时间
     *
     * @param key           自增key
     * @param addAndGet     自增值
     * @param expireSeconds 过期时间秒
     * @return
     */
    private final static String luaIncrementScript = """
                local key = KEYS[1]
                local increment = tonumber(ARGV[1])
                local expireTime = tonumber(ARGV[2])
                local flag = redis.call('incrby', key, increment)
                redis.call('expire', key, expireTime)
                return flag
            """;
    /**
     * 批量设置hash
     */
    private static final String luaHashMapScript = """
            for i = 1, #ARGV-2, 2 do
                 redis.call('HSET', KEYS[1], ARGV[i], ARGV[i + 1])
            end
            redis.call('EXPIRE', KEYS[1], tonumber(ARGV[#ARGV]))
            return
            """;
    /**
     * 设置单个hash字段
     */
    private static final String luaHashKeyValueScript = """
             local result = redis.call('HSET', KEYS[1], ARGV[1], ARGV[2])
             redis.call('EXPIRE', KEYS[1], tonumber(ARGV[3]))
             return result
            """;
    /**
     * 批量设置list
     */
    private static final String luaListLPushScript = """
                for i = 1, #ARGV-1, 1 do
                   redis.call('LPUSH', KEYS[1], ARGV[i])
                end
                redis.call('EXPIRE', KEYS[1], tonumber(ARGV[#ARGV]))
                return redis.call('LLEN', KEYS[1])
            """;
    /**
     * 批量设置list
     */
    private static final String luaListRPushScript = """
                for i = 1, #ARGV-1, 1 do
                   redis.call('RPUSH', KEYS[1], ARGV[i])
                end
                redis.call('EXPIRE', KEYS[1], tonumber(ARGV[#ARGV]))
                return redis.call('LLEN', KEYS[1])
            """;
    /**
     * 覆盖式设置list（存在key先删除）
     */
    private static final String luaListScript = """
                if redis.call('LLEN', KEYS[1]) > 0 then
                    redis.call('DEL', KEYS[1])
                end
                for i = 1, #ARGV-1 do
                    redis.call('LPUSH', KEYS[1], ARGV[i])
                end
                redis.call('EXPIRE', KEYS[1], tonumber(ARGV[#ARGV]))
                return redis.call('LLEN', KEYS[1])
            """;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * @param key   键
     * @param value 值
     *              默认10分钟缓存
     */
    @Override
    public void setString(String key, String value) {
        validateKey(key);
        stringRedisTemplate.opsForValue().set(key, value, Duration.ofMinutes(CacheConstant.TEN_MINUTES));
    }

    /**
     * @param key         键
     * @param value       值
     * @param timeSeconds 过期时间秒
     */
    @Override
    public void setString(String key, String value, Long timeSeconds) {
        validateKey(key);
        stringRedisTemplate.opsForValue().set(key, value, Duration.ofSeconds(timeSeconds));
    }

    /**
     * 自定义时间和单位
     *
     * @param key
     * @param value
     * @param duration
     */
    @Override
    public void setString(String key, String value, Duration duration) {
        validateKey(key);
        stringRedisTemplate.opsForValue().set(key, value, duration);
    }

    /**
     * @param key   键
     * @param value 值
     *              默认10分钟缓存
     */
    @Override
    public void setObject(String key, Object value) {
        validateKey(key);
        redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(CacheConstant.TEN_MINUTES));
    }

    /**
     * @param key         键
     * @param value       值
     * @param timeSeconds 过期时间秒
     */
    @Override
    public void setObject(String key, Object value, Long timeSeconds) {
        validateKey(key);
        redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(timeSeconds));
    }

    /**
     * 自定义时间和单位
     *
     * @param key
     * @param value
     * @param duration
     */
    @Override
    public void setObject(String key, Object value, Duration duration) {
        validateKey(key);
        redisTemplate.opsForValue().set(key, value, duration);
    }

    /**
     * 获取str
     *
     * @param key
     * @return
     */
    @Override
    public String getString(String key) {
        validateKey(key);
        Object object = stringRedisTemplate.opsForValue().get(key);
        return object == null ? null : object.toString();
    }

    /**
     * 获取obj
     *
     * @param key
     * @return
     */
    @Override
    public Object getObject(String key) {
        validateKey(key);
        return redisTemplate.opsForValue().get(key);
    }

    // 添加泛型支持

    /**
     * 获取obj
     *
     * @param key
     * @param type
     * @return
     */
    @Override
    public <T> T getObject(String key, Class<T> type) {
        validateKey(key);
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        if (!type.isInstance(value)) {
            // 类型不匹配通常意味着序列化配置不一致，静默返回null会掩盖问题，这里显式失败
            throw new IllegalStateException(
                    "Cached value type mismatch for key [" + key + "]: expected " + type.getName()
                            + " but was " + value.getClass().getName());
        }
        return type.cast(value);
    }

    /**
     * 存在key会先删除，直接存整个List，默认缓存10分钟
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    public Long setList(String key, List<Object> value) {
        validateKey(key);
        return setList(key, value, CacheConstant.TEN_MINUTES * 60);
    }

    /**
     * 存在key会先删除，直接存整个List，自定义过期时间
     *
     * @param key
     * @param value
     * @param timeSeconds
     * @return
     */
    @Override
    public Long setList(String key, List<Object> value, Long timeSeconds) {
        validateKey(key);
        long actualExpire = (timeSeconds != null) ? timeSeconds : CacheConstant.TEN_MINUTES * 60L;
        List<Object> args = new ArrayList<>(value);
        args.add(actualExpire); // 正确添加过期时间
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaListScript, Long.class);
        return redisTemplate.execute(redisScript, Collections.singletonList(key), args.toArray());
    }

    /**
     * 将value放队列的开始位置，默认缓存10分钟
     * <p>注意：此为 Redis 特有操作，仅在 Redis 缓存模式下可用</p>
     *
     * @param key
     * @param value
     * @return
     */
    public Long setListLPush(String key, List<Object> value) {
        validateKey(key);
        return setListLPush(key, value, CacheConstant.TEN_MINUTES * 60);
    }

    /**
     * 将value放队列的开始位置，自定义过期时间
     *
     * @param key
     * @param value
     * @param timeSeconds
     * @return
     */
    public Long setListLPush(String key, List<Object> value, Long timeSeconds) {
        validateKey(key);
        long actualExpire = (timeSeconds != null) ? timeSeconds : CacheConstant.TEN_MINUTES * 60L;
        List<Object> args = new ArrayList<>(value);
        args.add(actualExpire);
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaListLPushScript, Long.class);
        return redisTemplate.execute(redisScript, Collections.singletonList(key), args.toArray());
    }

    /**
     * 将value放队列的结束位置，默认缓存10分钟
     *
     * @param key
     * @param value
     * @return
     */
    public Long setListRPush(String key, List<Object> value) {
        validateKey(key);
        return setListRPush(key, value, CacheConstant.TEN_MINUTES * 60);
    }

    /**
     * 将value放队列的结束位置，自定义过期时间
     *
     * @param key
     * @param value
     * @param timeSeconds
     * @return
     */
    public Long setListRPush(String key, List<Object> value, Long timeSeconds) {
        validateKey(key);
        long actualExpire = (timeSeconds != null) ? timeSeconds : CacheConstant.TEN_MINUTES * 60L;
        List<Object> args = new ArrayList<>(value);
        args.add(actualExpire);
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaListRPushScript, Long.class);
        return redisTemplate.execute(redisScript, Collections.singletonList(key), args.toArray());
    }

    /**
     * 获取list
     *
     * @param key
     * @return
     */
    @Override
    public List<Object> getList(String key) {
        validateKey(key);
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * hash缓存，过期时间10秒
     *
     * @param key
     * @param map
     */
    @Override
    public void setHash(String key, Map<String, Object> map) {
        validateKey(key);
        setHash(key, map, CacheConstant.TEN_MINUTES * 60);
    }

    /**
     * hash缓存，过期时间秒
     *
     * @param key
     * @param map
     */
    @Override
    public void setHash(String key, Map<String, Object> map, Long timeSeconds) {
        validateKey(key);
        List<Object> newedArrayList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            newedArrayList.add(entry.getKey());
            newedArrayList.add(entry.getValue());
        }
        newedArrayList.add(timeSeconds);
        // 执行LUA脚本
        DefaultRedisScript<Void> redisScript = new DefaultRedisScript<>(luaHashMapScript, Void.class);
        redisTemplate.execute(redisScript, Collections.singletonList(key), newedArrayList.toArray());
    }

    /**
     * hash缓存，过期时间秒
     *
     * @param key
     * @param mapKey
     * @param mapValue
     */
    @Override
    public Long setHash(String key, String mapKey, Object mapValue) {
        validateKey(key);
        return setHash(key, mapKey, mapValue, CacheConstant.TEN_MINUTES * 60);
    }

    /**
     * hash缓存，过期时间秒
     *
     * @param key
     * @param mapKey
     * @param mapValue
     */
    @Override
    public Long setHash(String key, String mapKey, Object mapValue, Long timeSeconds) {
        validateKey(key);
        List<Object> newedArrayList = new ArrayList<>();
        newedArrayList.add(mapKey);
        newedArrayList.add(mapValue);
        newedArrayList.add(timeSeconds);
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaHashKeyValueScript, Long.class);
        return redisTemplate.execute(redisScript, Collections.singletonList(key), newedArrayList.toArray());
    }

    /**
     * 获取map value集合
     *
     * @param key
     * @return
     */
    @Override
    public List<Object> getHashValues(String key) {
        validateKey(key);
        return redisTemplate.opsForHash().values(key);
    }

    /**
     * 获取map key
     *
     * @param key
     * @param mapKey
     * @return
     */
    @Override
    public Object getHashValue(String key, String mapKey) {
        validateKey(key);
        return redisTemplate.opsForHash().get(key, mapKey);
    }

    /**
     * 获取map key集合
     *
     * @param key
     * @return
     */
    public Set<Object> getHashKeys(String key) {
        validateKey(key);
        return redisTemplate.opsForHash().keys(key);
    }

    /**
     * 获取map所有key-value
     *
     * @param key
     * @return
     */
    @Override
    public Map<Object, Object> getHashMap(String key) {
        validateKey(key);
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        return entries;
    }

    /**
     * 批量获取map key
     *
     * @param key
     * @param mapKeys
     * @return
     */
    @Override
    public List<Object> getHashValues(String key, List<String> mapKeys) {
        validateKey(key);
        return redisTemplate.opsForHash().multiGet(key, new ArrayList<>(mapKeys));
    }

    /**
     * 判断Map key是否存在
     *
     * @param key
     * @param mapKey
     * @return
     */
    @Override
    public Boolean hasHashKey(String key, String mapKey) {
        validateKey(key);
        return redisTemplate.opsForHash().hasKey(key, mapKey);
    }

    /**
     * 删除Map key
     *
     * @param key
     * @return
     */
    public Long delMapKey(String key, String mapKey) {
        validateKey(key);
        return redisTemplate.opsForHash().delete(key, mapKey);
    }

    /**
     * 续期
     *
     * @param key
     * @param timeSecond
     */
    @Override
    public Boolean expire(String key, Long timeSecond) {
        validateKey(key);
        return redisTemplate.expire(key, Duration.ofSeconds(timeSecond));
    }

    /**
     * 获取key过期时间，单位为秒
     *
     * @param key
     * @return
     */
    @Override
    public Long getKeyExpiration(String key) {
        validateKey(key);
        // 获取键的剩余生存时间，单位为秒
        return redisTemplate.getExpire(key);
    }

    /**
     * 是否存在key
     *
     * @param key
     * @return
     */
    @Override
    public Boolean hasKey(String key) {
        validateKey(key);
        return redisTemplate.hasKey(key);
    }

    /**
     * 普通缓存删除key，不适用list与map
     *
     * @param key
     * @return
     */
    @Override
    public Boolean del(String key) {
        validateKey(key);
        return redisTemplate.delete(key);
    }

    /**
     * 批量删除keys，建议小于1000
     *
     * @param keys
     * @return 实际删除的key数量
     */
    @Override
    public Long del(List<String> keys) {
        if (keys == null || keys.isEmpty())
            return 0L;
        List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String key : keys) {
                connection.keyCommands().del(key.getBytes());
            }
            return null;
        });
        // pipeline 中每个 del 返回其影响行数，汇总得到真实删除数
        long deleted = 0;
        for (Object result : results) {
            deleted += result instanceof Number number ? number.longValue() : 0L;
        }
        return deleted;
    }

    /**
     * 删除key前缀，如：key:*
     * <p>注意：此为 Redis 特有操作，仅在 Redis 缓存模式下可用</p>
     *
     * @param pattern
     * @return
     */
    public Long delKeyByPattern(String pattern) {
        return redisTemplate.execute((RedisCallback<Long>) connection -> {
            long count = 0;
            var cursor = connection.keyCommands().scan(ScanOptions.scanOptions().match(pattern).count(1000).build());
            List<byte[]> batch = new ArrayList<>();
            try {
                while (cursor.hasNext()) {
                    batch.add(cursor.next());
                    if (batch.size() >= 1000) {
                        Long delCount = connection.keyCommands().del(batch.toArray(new byte[0][0]));
                        if (delCount != null) {
                            count += delCount;
                        }
                        batch.clear();
                    }
                }
                if (!batch.isEmpty()) {
                    Long delCount = connection.keyCommands().del(batch.toArray(new byte[0][0]));
                    if (delCount != null) {
                        count += delCount;
                    }
                }
            } finally {
                cursor.close();
            }
            return count;
        });
    }

    /**
     * 递增1，默认不设置过期时间
     *
     * @param key
     * @return
     */
    @Override
    public Long increment(String key) {
        validateKey(key);
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 递增，设置过期时间
     *
     * @param key
     * @param addAndGet
     * @param expireSeconds 过期时间秒
     * @return
     */
    @Override
    public Long incrementAndExpire(String key, Long addAndGet, Long expireSeconds) {
        validateKey(key);

        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(luaIncrementScript, Long.class);
        // 确保expireTime是int类型
        return stringRedisTemplate.execute(redisScript, Collections.singletonList(key), String.valueOf(addAndGet),
                String.valueOf(expireSeconds));
    }

    /**
     * 递减，不设置过期时间
     *
     * @param key
     * @return
     */
    @Override
    public Long decrement(String key) {
        validateKey(key);
        return redisTemplate.opsForValue().decrement(key);
    }

    /**
     * 原子性设置字符串缓存，仅当键不存在时设置
     *
     * @param key         缓存键
     * @param value       缓存值
     * @param timeSeconds 过期时间（秒）
     * @return 是否设置成功
     */
    @Override
    public Boolean setStringIfAbsent(String key, String value, Long timeSeconds) {
        validateKey(key);
        validateValue(value, "value");
        validateTime(timeSeconds, "timeSeconds");
        return stringRedisTemplate.opsForValue().setIfAbsent(key, value, Duration.ofSeconds(timeSeconds));
    }

    /**
     * 校验 key 非空
     *
     * @param key 缓存键
     */
    private void validateKey(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Cache key must not be null or empty");
        }
    }

    /**
     * 校验值非空
     *
     * @param value     值
     * @param paramName 参数名
     */
    private void validateValue(Object value, String paramName) {
        if (value == null) {
            throw new IllegalArgumentException(paramName + " must not be null");
        }
    }

    /**
     * 校验时间非负
     *
     * @param timeSeconds 时间秒
     * @param paramName   参数名
     */
    private void validateTime(Long timeSeconds, String paramName) {
        if (timeSeconds != null && timeSeconds < 0) {
            throw new IllegalArgumentException(paramName + " must not be negative");
        }
    }

}
