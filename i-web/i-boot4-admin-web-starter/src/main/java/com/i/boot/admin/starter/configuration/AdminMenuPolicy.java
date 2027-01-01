package com.i.boot.admin.starter.configuration;

import com.i.boot.admin.starter.dto.SysMenuOutDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class AdminMenuPolicy {

    private static final Set<String> ONLINE = Set.of("sys:online:user:page", "sys:kickout:user",
            "sys:disable:user", "sys:disable:user:time", "sys:undisable:user");

    @Value("${i-boot.cache.type:}")
    private String cacheType;

    @Value("${i-boot.admin.rate-limit.enabled:false}")
    private boolean rateLimit;

    @Value("${i-boot.admin.sentinel.enabled:false}")
    private boolean sentinel;

    public List<SysMenuOutDto> available(List<SysMenuOutDto> menus, boolean admin) {
        return menus.stream().filter(menu -> {
            String mark = menu.getPermissionMark();
            if (mark == null) return true;
            if (mark.startsWith("sys:menu:")) return admin;
            if (mark.startsWith("sys:rate:limit:")) return rateLimit;
            if (mark.startsWith("sys:sentinel:")) return sentinel;
            if (ONLINE.contains(mark)) return "redis".equalsIgnoreCase(cacheType);
            return true;
        }).toList();
    }
}
