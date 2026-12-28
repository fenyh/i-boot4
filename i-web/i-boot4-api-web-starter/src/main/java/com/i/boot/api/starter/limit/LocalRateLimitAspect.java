package com.i.boot.api.starter.limit;

import cn.hutool.core.util.StrUtil;
import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.system.base.domain.SysRateLimitRule;
import io.github.resilience4j.ratelimiter.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/7/8 下午9:51
 * @description : 单交易全局流控（使用Hutool实现）
 */
@Aspect
@Component
@ConditionalOnProperty(
        name = "i-boot.rate.limit.type",
        havingValue = "sentinel",
        matchIfMissing = true
)
@Slf4j
public class LocalRateLimitAspect {

    @Pointcut("@annotation(io.swagger.v3.oas.annotations.Operation)")
    public void logPointCut() {
    }

    @Before("logPointCut()")
    public void before(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(attributes)) {
            return;
        }

        String requestURI = attributes.getRequest().getRequestURI();
        Map.Entry<SysRateLimitRule, RateLimiter> entry;
        synchronized (SysRateLimitRuleRefreshService.RATE_LIMITER_CONFIG_MAP) {
            if (!SysRateLimitRuleRefreshService.RATE_LIMITER_CONFIG_MAP.containsKey(requestURI)) {
                return;
            }
            entry = SysRateLimitRuleRefreshService.RATE_LIMITER_CONFIG_MAP.get(requestURI);
        }
        if (Objects.isNull(entry)) {
            return;
        }

        SysRateLimitRule sysRateLimitRule = entry.getKey();
        RateLimiter rateLimiter = entry.getValue();
        if (Objects.isNull(sysRateLimitRule) || Objects.isNull(rateLimiter)) {
            return;
        }

        if (!rateLimiter.acquirePermission()) {
            throw new BusinessBaseException(ResultEnum.ALL_RATE_LIMITER_REGISTRY_MESSAGE.getCode(),
                    StrUtil.isEmpty(sysRateLimitRule.getMessage()) ? ResultEnum.ALL_RATE_LIMITER_REGISTRY_MESSAGE.getMsg()
                            : sysRateLimitRule.getMessage());
        }
    }
}
