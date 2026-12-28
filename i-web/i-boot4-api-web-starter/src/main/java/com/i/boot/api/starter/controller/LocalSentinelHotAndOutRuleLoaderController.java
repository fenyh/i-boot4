package com.i.boot.api.starter.controller;

import com.i.boot.api.starter.service.SysSentinelRuleRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : hui
 * @date : Created in 2024/3/28 10:53
 * @description :
 */
@Tag(name = "刷新热点及外呼规则")
@RestController
@RequestMapping("/app/base/hot")
@ConditionalOnProperty(name = "i-boot.rate.hot.type", havingValue = "sentinel", matchIfMissing = false)
public class LocalSentinelHotAndOutRuleLoaderController {

    @Resource
    private SysSentinelRuleRefreshService sysSentinelRuleRefreshService;

    @Operation(summary = "刷新")
    @GetMapping("/refresh")
    public Boolean refresh() {
        return sysSentinelRuleRefreshService.refresh();
    }

}
