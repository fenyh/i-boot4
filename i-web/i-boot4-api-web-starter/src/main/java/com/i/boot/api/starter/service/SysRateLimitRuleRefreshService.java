package com.i.boot.api.starter.service;

import com.i.boot.system.base.domain.SysRateLimitRule;
import io.github.resilience4j.ratelimiter.RateLimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author : hui
 * @date : Created in 2024/7/9 下午7:00
 * @description :
 */
public interface SysRateLimitRuleRefreshService {
    Map<String, Map.Entry<SysRateLimitRule, RateLimiter>> RATE_LIMITER_CONFIG_MAP = new ConcurrentHashMap<>();

    public boolean refresh();
}
