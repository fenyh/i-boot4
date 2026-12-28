package com.i.boot.api.starter.controller;

import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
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
@Tag(name = "刷新限规则")
@RestController
@RequestMapping("/app/base/limit")
@ConditionalOnProperty(name = "i-boot.rate.limit.type", havingValue = "sentinel", matchIfMissing = false)
public class LocalRateLimitRuleLoaderController {

    @Resource
    private SysRateLimitRuleRefreshService sysRateLimitRuleRefreshService;

    @Operation(summary = "刷新")
    @GetMapping("/refresh")
    public Boolean refresh() {

        return sysRateLimitRuleRefreshService.refresh();
    }
}
