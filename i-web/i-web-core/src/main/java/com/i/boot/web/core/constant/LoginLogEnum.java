package com.i.boot.web.core.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : hui
 * @date : Created in 2022/7/4 23:23
 * @description : 操作日志枚举
 */
@Getter
@AllArgsConstructor
public enum LoginLogEnum {
    /**
     * 操作标识，登录
     */
    LOGIN("登录"),
    LOGOUT("登出");

    private final String value;
}
