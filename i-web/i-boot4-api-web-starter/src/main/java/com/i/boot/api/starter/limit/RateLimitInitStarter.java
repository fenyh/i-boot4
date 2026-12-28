package com.i.boot.api.starter.limit;

import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
import com.i.boot.system.base.domain.SysRateLimitRule;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author : hui
 * @date : Created in 2024/7/8 下午9:47
 * @description : 流控配置初始化
 */
@Slf4j
@Component
public class RateLimitInitStarter implements ApplicationRunner {

    public final static Map<String, SysRateLimitRule> ALL_RATE_LIMITER_REGISTRY_MAP = new ConcurrentHashMap<>();

    @Resource
    private SysRateLimitRuleRefreshService sysRateLimitRuleRefreshService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        sysRateLimitRuleRefreshService.refresh();
    }
}
