package com.i.boot.web.core.strategy;

import cn.hutool.core.util.DesensitizedUtil;

import java.util.function.Function;

/**
 * @author : hui
 * @date : Created in 2022/6/27 16:54
 * @description : 脱敏策略
 */
public enum DesensitizedStrategy {
    /**
     * 用户名
     */
    REAL_NAME(DesensitizedUtil::chineseName),
    /**
     * 身份证
     */
    ID_CARD(s -> DesensitizedUtil.idCardNum(s, 1, 1)),
    /**
     * 手机号
     */
    PHONE(DesensitizedUtil::mobilePhone),
    /**
     * 地址
     */
    ADDRESS(s -> DesensitizedUtil.address(s, 2)),
    /**
     * 银行卡
     */
    BANKCARD(DesensitizedUtil::bankCard),
    /**
     * 邮箱地址
     */
    EMAIL(DesensitizedUtil::email);

    private final Function<String, String> desensitizer;

    DesensitizedStrategy(Function<String, String> desensitizer) {
        this.desensitizer = desensitizer;
    }

    public Function<String, String> desensitizer() {
        return desensitizer;
    }
}
