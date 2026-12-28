package com.i.boot.api.starter.limit;

import cn.hutool.core.util.StrUtil;
import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.EntryType;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.dtflys.forest.http.ForestRequest;
import com.dtflys.forest.interceptor.ForestInterceptor;
import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.system.base.domain.SysSentinelRule;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/7/8 下午9:51
 * @description : 请求第三方 熔断处置
 */
@Component
public class SentinelOutFlowControlAspect<T> implements ForestInterceptor {
    private static final Object[] OBJECTS0 = new Object[0];

    @Override
    public boolean beforeExecute(ForestRequest request) {
        //配置
        //未配置熔断，则跳过
        synchronized (SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP) {
            if (!SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.containsKey(request.getUrl())) {
                return true;
            }
        }

        Entry entry = null;
        try {
            entry = SphU.entry(request.getUrl(), EntryType.OUT, 1, OBJECTS0);
            return true;
        } catch (BlockException e) {
            String message;
            SysSentinelRule sysSentinelRule;
            synchronized (SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP) {
                sysSentinelRule = SentinelRuleInitStarter.SENTINEL_RULE_REGISTRY_MAP.get(request.getUrl()).get(2);
            }
            if (Objects.isNull(sysSentinelRule)) {
                message = ResultEnum.OUT_RATE_LIMITER_REGISTRY_MESSAGE.getMsg();
            } else {
                message = sysSentinelRule.getMessage();
            }
            throw new BusinessBaseException(ResultEnum.OUT_RATE_LIMITER_REGISTRY_MESSAGE.getCode(),
                    StrUtil.isEmpty(message) ?
                            ResultEnum.OUT_RATE_LIMITER_REGISTRY_MESSAGE.getMsg() :
                            message);
        } finally {
            if (Objects.nonNull(entry)) {
                entry.exit(1, OBJECTS0);
            }
        }
    }
}
