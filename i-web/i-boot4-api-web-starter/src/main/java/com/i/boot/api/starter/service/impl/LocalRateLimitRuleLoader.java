package com.i.boot.api.starter.service.impl;

import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysRateLimitRule;
import com.mybatisflex.core.query.QueryChain;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * @author : hui
 * @date : Created in 2024/7/9 下午7:01
 * @description : 远程调用方
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "i-boot.rate.limit.type", havingValue = "sentinel", matchIfMissing = false)
public class LocalRateLimitRuleLoader implements SysRateLimitRuleRefreshService {


    @Override
    public boolean refresh() {
        log.info("------本地加载流控配置开始------");
        List<SysRateLimitRule> sysRateLimitRuleList = QueryChain.of(SysRateLimitRule.class)
                .from(SysRateLimitRule.class)
                .eq(SysRateLimitRule::getDicStatus,
                        StatusEnum.AVAILABLE.getCode())
                .list();
        synchronized (RATE_LIMITER_CONFIG_MAP) {
            RATE_LIMITER_CONFIG_MAP.clear();
            for (SysRateLimitRule sysRateLimitRule : sysRateLimitRuleList) {
                RateLimiterConfig rateLimiterConfig = RateLimiterConfig.custom()
                        .limitForPeriod(sysRateLimitRule.getLimitForPeriod())//次数
                        .limitRefreshPeriod(Duration.ofSeconds(sysRateLimitRule.getLimitRefreshPeriod()))//时间秒
                        .timeoutDuration(Duration.ZERO) //超时时间
                        .build();
                RateLimiter rateLimiter = RateLimiter.of(sysRateLimitRule.getApiUri(), rateLimiterConfig);
                RATE_LIMITER_CONFIG_MAP.put(sysRateLimitRule.getApiUri(), Map.entry(sysRateLimitRule, rateLimiter));
            }
        }
        log.info("------本地加载流控配置成功------");
        return true;
    }
}
