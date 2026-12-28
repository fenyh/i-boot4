package com.i.boot.api.starter.limit;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.web.core.constant.RateLimitEnum;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.system.base.domain.SysRateLimitRule;
import jakarta.annotation.Resource;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/7/8 下午9:51
 * @description : 单交易全局流控
 */
@Aspect
@Component
@ConditionalOnProperty(name = "i-boot.rate.limit.type", havingValue = "redis", matchIfMissing = false)
public class RedissonRateLimitAspect {

    @Resource
    private RedissonClient redissonClient;

    @Pointcut("@annotation(io.swagger.v3.oas.annotations.Operation)")
    public void logPointCut() {
    }

    @Before("logPointCut()")
    public void before() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(attributes)) {
            return;
        }
        String requestURI = attributes.getRequest().getRequestURI();
        SysRateLimitRule sysRateLimitRule = RateLimitInitStarter.ALL_RATE_LIMITER_REGISTRY_MAP.get(requestURI);
        if (Objects.isNull(sysRateLimitRule)) {
            return;
        }
        RRateLimiter redissonClientRateLimiter = redissonClient.getRateLimiter(requestURI);
        //limitForPeriod限流次数，limitRefreshPeriod限流时间间隔
        redissonClientRateLimiter.trySetRate(
                RateLimitEnum.SINGLE.getCode().equals(sysRateLimitRule.getDicLimit())
                        ? RateType.PER_CLIENT : RateType.OVERALL,
                sysRateLimitRule.getLimitForPeriod(),
                Duration.ofSeconds(Convert.toLong(sysRateLimitRule.getLimitRefreshPeriod()))
        );
        if (!redissonClientRateLimiter.tryAcquire()) {
            throw new BusinessBaseException(ResultEnum.ALL_RATE_LIMITER_REGISTRY_MESSAGE.getCode(),
                    StrUtil.isEmpty(sysRateLimitRule.getMessage()) ? ResultEnum.ALL_RATE_LIMITER_REGISTRY_MESSAGE.getMsg()
                            : sysRateLimitRule.getMessage());
        }
    }

}
