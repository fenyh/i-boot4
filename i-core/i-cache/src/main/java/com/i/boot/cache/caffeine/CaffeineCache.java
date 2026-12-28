package com.i.boot.cache.caffeine;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.i.boot.cache.Cache;
import com.i.boot.cache.CacheConstant;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Caffeine缓存实现
 *
 * @author : hui
 * date : 2026/3/10 10:24
 * @description :
 */
@Slf4j
public class CaffeineCache implements Cache {

    private static final Duration DEFAULT_EXPIRATION = Duration.ofMinutes(CacheConstant.TEN_MINUTES);
    private static final long NO_EXPIRATION = Long.MAX_VALUE;

    private final com.github.benmanes.caffeine.cache.Cache<String, CacheEntry<Object>> cache;

    /**
     * 默认构造函数
     */
    public CaffeineCache() {
        this(10000L, false);
    }

    /**
     * 带参数的构造函数
     *
     * @param maximumSize 最大容量
     * @param enableStats 是否启用统计
     */
    public CaffeineCache(Long maximumSize, Boolean enableStats) {
        var caffeineBuilder = Caffeine.newBuilder()
                .maximumSize(maximumSize != null ? maximumSize : 10000L);

        if (enableStats != null && enableStats) {
            caffeineBuilder.recordStats();
        }

        this.cache = caffeineBuilder.build();
    }

    @Override
    public void setString(String key, String value) {
        validateKey(key);
        validateValue(value, "value");
        putCacheValue(key, value, DEFAULT_EXPIRATION);
    }

    @Override
    public void setString(String key, String value, Long timeSeconds) {
        validateKey(key);
        validateValue(value, "value");
        validateTime(timeSeconds, "timeSeconds");
        putCacheValue(key, value, toDuration(timeSeconds, DEFAULT_EXPIRATION));
    }

    @Override
    public void setString(String key, String value, Duration duration) {
        validateKey(key);
        validateValue(value, "value");
        validateDuration(duration, "duration");
        putCacheValue(key, value, normalizeDuration(duration, DEFAULT_EXPIRATION));
    }

    @Override
    public void setObject(String key, Object value) {
        validateKey(key);
        validateValue(value, "value");
        putCacheValue(key, value, DEFAULT_EXPIRATION);
    }

    @Override
    public void setObject(String key, Object value, Long timeSeconds) {
        validateKey(key);
        validateValue(value, "value");
        validateTime(timeSeconds, "timeSeconds");
        putCacheValue(key, value, toDuration(timeSeconds, DEFAULT_EXPIRATION));
    }

    @Override
    public void setObject(String key, Object value, Duration duration) {
        validateKey(key);
        validateValue(value, "value");
        validateDuration(duration, "duration");
        putCacheValue(key, value, normalizeDuration(duration, DEFAULT_EXPIRATION));
    }

    @Override
    public String getString(String key) {
        validateKey(key);
        Object value = getCacheValue(key);
        return Objects.toString(value, null);
    }

    @Override
    public Object getObject(String key) {
        validateKey(key);
        return getCacheValue(key);
    }

    @Override
    public <T> T getObject(String key, Class<T> type) {
        validateKey(key);
        validateType(type, "type");
        Object value = getCacheValue(key);
        return type.isInstance(value) ? type.cast(value) : null;
    }

    @Override
    public Long setList(String key, List<Object> value) {
        validateKey(key);
        validateCollection(value, "value");
        putCacheValue(key, new ArrayList<>(value), DEFAULT_EXPIRATION);
        return (long) value.size();
    }

    @Override
    public Long setList(String key, List<Object> value, Long timeSeconds) {
        validateKey(key);
        validateCollection(value, "value");
        validateTime(timeSeconds, "timeSeconds");
        putCacheValue(key, new ArrayList<>(value), toDuration(timeSeconds, DEFAULT_EXPIRATION));
        return (long) value.size();
    }

    @Override
    public List<Object> getList(String key) {
        Object value = getCacheValue(key);
        return value instanceof List<?> list ? new ArrayList<>((List<Object>) list) : Collections.emptyList();
    }

    @Override
    public void setHash(String key, Map<String, Object> map) {
        putCacheValue(key, new HashMap<>(map), DEFAULT_EXPIRATION);
    }

    @Override
    public void setHash(String key, Map<String, Object> map, Long timeSeconds) {
        putCacheValue(key, new HashMap<>(map), toDuration(timeSeconds, DEFAULT_EXPIRATION));
    }

    @Override
    public Long setHash(String key, String mapKey, Object mapValue) {
        Map<String, Object> map = getMutableHashValue(key);
        map.put(mapKey, mapValue);
        putCacheValue(key, map, DEFAULT_EXPIRATION);
        return 1L;
    }

    @Override
    public Long setHash(String key, String mapKey, Object mapValue, Long timeSeconds) {
        Map<String, Object> map = getMutableHashValue(key);
        map.put(mapKey, mapValue);
        putCacheValue(key, map, toDuration(timeSeconds, DEFAULT_EXPIRATION));
        return 1L;
    }

    @Override
    public List<Object> getHashValues(String key) {
        Map<String, Object> map = getHashValue(key);
        return map != null ? new ArrayList<>(map.values()) : Collections.emptyList();
    }

    @Override
    public Object getHashValue(String key, String mapKey) {
        Map<String, Object> map = getHashValue(key);
        return map != null ? map.get(mapKey) : null;
    }

    @Override
    public Set<Object> getHashKeys(String key) {
        Map<String, Object> map = getHashValue(key);
        return map != null ? new HashSet<>(map.keySet()) : Collections.emptySet();
    }

    @Override
    public Map<Object, Object> getHashMap(String key) {
        Map<String, Object> map = getHashValue(key);
        if (map == null) {
            return Collections.emptyMap();
        }
        Map<Object, Object> result = new HashMap<>(map.size());
        result.putAll(map);
        return result;
    }

    @Override
    public List<Object> getHashValues(String key, List<String> mapKeys) {
        Map<String, Object> map = getHashValue(key);
        List<Object> result = new ArrayList<>();
        if (map != null) {
            for (String mapKey : mapKeys) {
                result.add(map.get(mapKey));
            }
        }
        return result;
    }

    @Override
    public Boolean hasHashKey(String key, String mapKey) {
        Map<String, Object> map = getHashValue(key);
        return map != null && map.containsKey(mapKey);
    }

    @Override
    public Long delMapKey(String key, String mapKey) {
        CacheEntry<Object> entry = getLiveEntry(cache, key);
        if (entry == null || !(entry.value() instanceof Map<?, ?> rawMap)) {
            return 0L;
        }
        Map<String, Object> map = new HashMap<>();
        for (Map.Entry<?, ?> e : rawMap.entrySet()) {
            if (e.getKey() instanceof String keyStr) {
                map.put(keyStr, e.getValue());
            }
        }
        if (map.remove(mapKey) != null) {
            putCacheValue(key, map, getRemainingDuration(entry));
            return 1L;
        }
        return 0L;
    }

    @Override
    public Boolean expire(String key, Long timeSecond) {
        Duration duration = toDuration(timeSecond, DEFAULT_EXPIRATION);
        Object value = getCacheValue(key);
        if (value != null) {
            putCacheValue(key, value, duration);
            return true;
        }
        return false;
    }

    @Override
    public Long getKeyExpiration(String key) {
        CacheEntry<Object> cacheEntry = getLiveEntry(cache, key);
        return cacheEntry != null ? cacheEntry.remainingSeconds(System.nanoTime()) : 0L;
    }

    @Override
    public Boolean hasKey(String key) {
        return getCacheValue(key) != null;
    }

    @Override
    public Boolean del(String key) {
        cache.invalidate(key);
        return true;
    }

    @Override
    public Long del(List<String> keys) {
        for (String key : keys) {
            del(key);
        }
        return (long) keys.size();
    }

    @Override
    public Long increment(String key) {
        AtomicLong result = new AtomicLong();
        cache.asMap().compute(key, (cacheKey, existingEntry) -> {
            long currentValue = getNumericValue(existingEntry);
            long nextValue = currentValue + 1;
            result.set(nextValue);
            return new CacheEntry<>(nextValue, NO_EXPIRATION);
        });
        return result.get();
    }

    @Override
    public Long incrementAndExpire(String key, Long addAndGet, Long expireSeconds) {
        Duration duration = toDuration(expireSeconds, DEFAULT_EXPIRATION);
        AtomicLong result = new AtomicLong();
        cache.asMap().compute(key, (cacheKey, existingEntry) -> {
            long currentValue = getNumericValue(existingEntry);
            long nextValue = currentValue + (addAndGet == null ? 0L : addAndGet);
            result.set(nextValue);
            return new CacheEntry<>(nextValue, toExpireAt(duration));
        });
        return result.get();
    }

    @Override
    public Long decrement(String key) {
        AtomicLong result = new AtomicLong();
        cache.asMap().compute(key, (cacheKey, existingEntry) -> {
            long currentValue = getNumericValue(existingEntry);
            long nextValue = currentValue - 1;
            result.set(nextValue);
            return new CacheEntry<>(nextValue, NO_EXPIRATION);
        });
        return result.get();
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
        Duration duration = toDuration(timeSeconds, DEFAULT_EXPIRATION);
        CacheEntry<Object> newEntry = new CacheEntry<>(value, toExpireAt(duration));
        CacheEntry<Object> existingEntry = cache.asMap().putIfAbsent(key, newEntry);
        return existingEntry == null;
    }

    private void putCacheValue(String key, Object value, Duration duration) {
        cache.put(key, new CacheEntry<>(value, toExpireAt(duration)));
    }

    private Object getCacheValue(String key) {
        CacheEntry<Object> entry = getLiveEntry(cache, key);
        return entry == null ? null : entry.value();
    }

    private Map<String, Object> getHashValue(String key) {
        Object value = getCacheValue(key);
        if (value instanceof Map<?, ?> rawMap) {
            Map<String, Object> result = new HashMap<>();
            for (Map.Entry<?, ?> e : rawMap.entrySet()) {
                if (e.getKey() instanceof String && e.getValue() != null) {
                    result.put((String) e.getKey(), e.getValue());
                }
            }
            return result;
        }
        return null;
    }

    private List<Object> getMutableList(String key) {
        Object value = getCacheValue(key);
        if (value instanceof List<?> list) {
            List<Object> result = new ArrayList<>();
            for (Object item : list) {
                result.add(item);
            }
            return result;
        }
        return new ArrayList<>();
    }

    private Map<String, Object> getMutableHashValue(String key) {
        Map<String, Object> hashValue = getHashValue(key);
        return hashValue == null ? new HashMap<>() : hashValue;
    }

    private long getNumericValue(CacheEntry<Object> entry) {
        if (entry == null || entry.isExpired(System.nanoTime())) {
            return 0L;
        }
        Object value = entry.value();
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private Duration getRemainingDuration(CacheEntry<?> entry) {
        if (entry == null || entry.expiresAtNanos() == NO_EXPIRATION) {
            return DEFAULT_EXPIRATION;
        }
        long remainingNanos = Math.max(0L, entry.expiresAtNanos() - System.nanoTime());
        return Duration.ofNanos(remainingNanos);
    }

    private <T> CacheEntry<T> getLiveEntry(com.github.benmanes.caffeine.cache.Cache<String, CacheEntry<T>> targetCache, String key) {
        CacheEntry<T> entry = targetCache.getIfPresent(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(System.nanoTime())) {
            targetCache.invalidate(key);
            return null;
        }
        return entry;
    }

    private long toExpireAt(Duration duration) {
        if (duration == null) {
            return NO_EXPIRATION;
        }
        long now = System.nanoTime();
        long ttlNanos = Math.max(duration.toNanos(), 0L);
        long maxDelta = Long.MAX_VALUE - now;
        return now + Math.min(ttlNanos, maxDelta);
    }

    private Duration toDuration(Long timeSeconds, Duration defaultDuration) {
        if (timeSeconds == null) {
            return defaultDuration;
        }
        return Duration.ofSeconds(Math.max(timeSeconds, 0L));
    }

    private Duration normalizeDuration(Duration duration, Duration defaultDuration) {
        return duration == null ? defaultDuration : duration;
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
     * 校验类型非空
     *
     * @param type      类型
     * @param paramName 参数名
     */
    private void validateType(Class<?> type, String paramName) {
        if (type == null) {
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

    /**
     * 校验 Duration 非负
     *
     * @param duration  时长
     * @param paramName 参数名
     */
    private void validateDuration(Duration duration, String paramName) {
        if (duration != null && duration.isNegative()) {
            throw new IllegalArgumentException(paramName + " must not be negative");
        }
    }

    /**
     * 校验集合非空
     *
     * @param collection 集合
     * @param paramName  参数名
     */
    private void validateCollection(Collection<?> collection, String paramName) {
        if (collection == null) {
            throw new IllegalArgumentException(paramName + " must not be null");
        }
    }

    /**
     * 校验 Map 非空
     *
     * @param map       Map
     * @param paramName 参数名
     */
    private void validateMap(Map<?, ?> map, String paramName) {
        if (map == null) {
            throw new IllegalArgumentException(paramName + " must not be null");
        }
    }

    /**
     * 缓存条目记录
     *
     * @param <T> 值类型
     */
    private record CacheEntry<T>(T value, long expiresAtNanos) {
        private boolean isExpired(long nowNanos) {
            return expiresAtNanos != NO_EXPIRATION && nowNanos >= expiresAtNanos;
        }

        private long remainingSeconds(long nowNanos) {
            if (expiresAtNanos == NO_EXPIRATION) {
                return -1L;
            }
            return TimeUnit.NANOSECONDS.toSeconds(Math.max(0L, expiresAtNanos - nowNanos));
        }
    }
}
