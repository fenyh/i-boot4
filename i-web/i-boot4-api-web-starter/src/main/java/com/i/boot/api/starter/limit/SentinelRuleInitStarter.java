package com.i.boot.api.starter.limit;

import com.i.boot.system.base.domain.SysSentinelRule;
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
public class SentinelRuleInitStarter implements ApplicationRunner {

    public static final Map<String, Map<Integer, SysSentinelRule>> SENTINEL_RULE_REGISTRY_MAP = new ConcurrentHashMap<>();
    @Resource
    private com.i.boot.api.starter.service.SysSentinelRuleRefreshService sysSentinelRuleRefreshService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        sysSentinelRuleRefreshService.refresh();
    }
}
