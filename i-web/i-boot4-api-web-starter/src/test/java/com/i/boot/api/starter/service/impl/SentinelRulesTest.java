package com.i.boot.api.starter.service.impl;

import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.i.boot.api.starter.limit.SentinelRuleInitStarter;
import com.i.boot.system.base.domain.SysSentinelRule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SentinelRulesTest {
    @Test
    void removesLastHotAndOutboundRulesOnReload() {
        var out = rule("OUT");
        try {
            SentinelRules.replace(List.of(rule("HOT"), out));
            assertEquals(1, ParamFlowRuleManager.getRules().size());
            assertEquals(1, FlowRuleManager.getRules().size());

            SentinelRules.replace(List.of(out));
            assertTrue(ParamFlowRuleManager.getRules().isEmpty());
            assertEquals(1, FlowRuleManager.getRules().size());

            SentinelRules.replace(List.of());
            assertTrue(FlowRuleManager.getRules().isEmpty());
            assertTrue(SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.isEmpty());
        } finally {
            SentinelRules.replace(List.of());
        }
    }

    private SysSentinelRule rule(String type) {
        var rule = new SysSentinelRule();
        rule.setDicType(type);
        rule.setApiUri("/test/" + type);
        rule.setGrade(1);
        rule.setCount(10);
        rule.setDurationInSec(1);
        return rule;
    }
}
