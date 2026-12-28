package com.i.boot.api.starter.limit;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.EntryType;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.i.boot.cache.Cache;
import com.i.boot.system.base.domain.SysSentinelRule;
import jakarta.annotation.Resource;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/7/8 下午9:51
 * @description : 动态加载热点接口，结果缓存至Redis
 */
@Aspect
@Component
@ConditionalOnProperty(name = "i-boot.sentinel.hot.enabled", havingValue = "true", matchIfMissing = false)
public class SentinelHotControlAspect {


    @Resource
    private Cache iCache;

    @Value("${sa-token.token-name:IBoot}")
    private String userToken;
    @Value("${i-boot.sentinel.hot-cache-time-seconds:600}")
    private Long hotCacheTimeSeconds;

    @Pointcut("@annotation(io.swagger.v3.oas.annotations.Operation)")
    public void logPointCut() {
    }

    @Around(value = "logPointCut()")
    public Object doAfterReturning(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        //请求地址
        if (Objects.isNull(attributes)) {
            return joinPoint.proceed();
        }
        String requestURI = attributes.getRequest().getRequestURI();

        //未配置热点，则跳过
        synchronized (SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP) {
            if (!SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.containsKey(requestURI)) {
                return joinPoint.proceed();
            }
        }
        //请求参数
        Object[] args = joinPoint.getArgs();
        Object proceed;
        Entry entry = null;
        try {
            entry = SphU.entry(requestURI, EntryType.IN, 1, args);
            proceed = joinPoint.proceed();
        } catch (BlockException e) {
            String token = attributes.getRequest().getHeader(userToken);
            SysSentinelRule sysSentinelRule;
            synchronized (SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP) {
                sysSentinelRule = SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.get(requestURI).get(1);
            }
            if (!Objects.isNull(sysSentinelRule)) {
                token = (1 == sysSentinelRule.getUseLoginToken() ? token : "");
            }
            String pathKey = requestURI.replace('/', '_');
            String payload = StrUtil.format("{}|{}", JSONUtil.toJsonStr(args), StrUtil.blankToDefault(token, ""));
            String key = StrUtil.format("{}{}_{}", "hot", pathKey, sha256Hex(payload));
            Object cachedResult = iCache.getObject(key);
            if (Objects.nonNull(cachedResult)) {
                return cachedResult;
            }
            proceed = joinPoint.proceed();
            // 默认缓存10分钟，支持配置覆盖
            iCache.setObject(key, proceed, hotCacheTimeSeconds);
        } finally {
            if (Objects.nonNull(entry)) {
                entry.exit(1, args);
            }
        }

        return proceed;
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("生成热点缓存键摘要失败", ex);
        }
    }
}
