package com.i.boot.api.starter.service.impl;

import com.i.boot.api.starter.limit.RateLimitInitStarter;
import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysRateLimitRule;
import com.mybatisflex.core.query.QueryChain;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/7/9 下午7:01
 * @description : 提供方
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "i-boot.rate.limit.type", havingValue = "redis", matchIfMissing = true)
public class SysRateLimitRuleLoadOrRefreshSubscriber implements SysRateLimitRuleRefreshService {

    @Resource
    private RedissonClient redissonClient;


    @Override
    public boolean refresh() {
        log.info("------刷新流控配置开始------");
        List<SysRateLimitRule> sysRateLimitRuleList = QueryChain.of(SysRateLimitRule.class)
                .from(SysRateLimitRule.class)
                .eq(SysRateLimitRule::getDicStatus,
                        StatusEnum.AVAILABLE.getCode())
                .list();
        RateLimitInitStarter.ALL_RATE_LIMITER_REGISTRY_MAP.clear();
        for (SysRateLimitRule sysRateLimitRule : sysRateLimitRuleList) {
            //limitForPeriod限流次数，limitRefreshPeriod限流时间间隔
            RateLimitInitStarter.ALL_RATE_LIMITER_REGISTRY_MAP.put(sysRateLimitRule.getApiUri(), sysRateLimitRule);
            RRateLimiter rateLimiter = redissonClient.getRateLimiter(sysRateLimitRule.getApiUri());
            if (rateLimiter.isExists()) {
                rateLimiter.delete();
            }
        }
        log.info("------刷新流控配置成功------");
        return true;
    }
}
