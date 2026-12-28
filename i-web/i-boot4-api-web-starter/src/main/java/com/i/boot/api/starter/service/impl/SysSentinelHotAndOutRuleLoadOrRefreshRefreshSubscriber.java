package com.i.boot.api.starter.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.i.boot.api.starter.limit.SentinelRuleInitStarter;
import com.i.boot.api.starter.limit.SentinelTypeEnum;
import com.i.boot.api.starter.service.SysSentinelRuleRefreshService;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysSentinelRule;
import com.mybatisflex.core.query.QueryChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author : hui
 * @date : Created in 2024/7/9 下午7:01
 * @description : 提供方
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "i-boot.rate.hot.type", havingValue = "redis", matchIfMissing = true)
public class SysSentinelHotAndOutRuleLoadOrRefreshRefreshSubscriber implements SysSentinelRuleRefreshService {

    @Override
    public boolean refresh() {
        log.info("------刷新Sentinel热点及熔断配置开始------");
        List<SysSentinelRule> sysSentinelRuleList = QueryChain.of(SysSentinelRule.class)
                .from(SysSentinelRule.class)
                .eq(SysSentinelRule::getDicStatus,
                        StatusEnum.AVAILABLE.getCode())
                .list();
        //先清空配置
        ParamFlowRuleManager.getRules().clear();
        FlowRuleManager.getRules().clear();
        List<ParamFlowRule> paramFlowRules = new ArrayList<>();
        List<FlowRule> flowRules = new ArrayList<>();

        synchronized (SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP) {
            SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.clear();
            for (SysSentinelRule sysSentinelRule : sysSentinelRuleList) {
            if (SentinelTypeEnum.HOT.getType().equals(sysSentinelRule.getDicType())) {
                //DurationInSec发生的请求数超过count，缓存10min
                ParamFlowRule rule = new ParamFlowRule();
                rule.setResource(sysSentinelRule.getApiUri());
                rule.setGrade(sysSentinelRule.getGrade()); //1标识qps，0标识thread
                rule.setCount(sysSentinelRule.getCount());
                rule.setDurationInSec(sysSentinelRule.getDurationInSec());
                rule.setParamIdx(0);
                paramFlowRules.add(rule);
                SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP
                        .computeIfAbsent(sysSentinelRule.getApiUri(), key -> new ConcurrentHashMap<>())
                        .put(1, sysSentinelRule);
            } else if (SentinelTypeEnum.OUT.getType().equals(sysSentinelRule.getDicType())) {
                //1s内发生的请求数超过count
                FlowRule flowRule = new FlowRule();
                flowRule.setResource(sysSentinelRule.getApiUri());
                flowRule.setGrade(sysSentinelRule.getGrade());//1标识qps，0标识thread
                flowRule.setCount(sysSentinelRule.getCount());
                flowRule.setLimitApp("default");
                flowRules.add(flowRule);
                SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP
                        .computeIfAbsent(sysSentinelRule.getApiUri(), key -> new ConcurrentHashMap<>())
                        .put(2, sysSentinelRule);
            } else {
                //其他类型不处理
                log.info("------不支持的Sentinel规则类型：apiUrl:{},type:{}", sysSentinelRule.getApiUri(), sysSentinelRule.getDicType());
            }
            }
        }

        if (CollUtil.isNotEmpty(paramFlowRules)) {
            ParamFlowRuleManager.loadRules(paramFlowRules);
        }
        if (CollUtil.isNotEmpty(flowRules)) {
            FlowRuleManager.loadRules(flowRules);
        }
        log.info("------刷新Sentinel热点及熔断配置成功------");
        return true;
    }
}
