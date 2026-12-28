package com.i.boot.web.core.constant;

import com.i.boot.utils.exception.BusinessBaseException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:07
 * @description : 流控
 */
@Getter
@AllArgsConstructor
public enum RateLimitEnum {
    /**
     * 客户端单交易流控
     * 客户端指的是链接redis的客户端，也就是java服务
     */
    SINGLE("1", "客户端单交易流控"),
    /**
     * 全局单交易流控
     */
    ALL("2", "全局单交易流控");

    private final String code;
    private final String msg;

    public static void validStatus(String code) {
        boolean match = Arrays.stream(values())
                .anyMatch(it -> it.getCode().equals(code));
        if (!match) {
            throw new BusinessBaseException("枚举值错误");
        }
    }

    /**
     * 获取描述
     *
     * @param code
     * @return
     */
    public static String getMsg(String code) {
        for (RateLimitEnum statusEnum : RateLimitEnum.values()) {
            if (Objects.equals(statusEnum.getCode(), code)) {
                return statusEnum.getMsg();
            }
        }
        return null;
    }
}
