package com.i.boot.api.starter.service.impl;

import com.i.boot.api.starter.configuration.ConditionalOnRuleMode;
import com.i.boot.api.starter.service.SysSentinelRuleRefreshService;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysSentinelRule;
import com.mybatisflex.core.query.QueryChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/7/9 下午7:01
 * @description : 提供方
 */
@Slf4j
@Service
@ConditionalOnRuleMode(property = "i-boot.rate.hot.type", value = "redis")
public class SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber implements SysSentinelRuleRefreshService {

    @Override
    public boolean refresh() {
        log.info("------刷新Sentinel热点及熔断配置开始------");
        List<SysSentinelRule> sysSentinelRuleList = QueryChain.of(SysSentinelRule.class)
                .from(SysSentinelRule.class)
                .eq(SysSentinelRule::getDicStatus,
                        StatusEnum.AVAILABLE.getCode())
                .list();
        SentinelRules.replace(sysSentinelRuleList);
        log.info("------刷新Sentinel热点及熔断配置成功------");
        return true;
    }
}
