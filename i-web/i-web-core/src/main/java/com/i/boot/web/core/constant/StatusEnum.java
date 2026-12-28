package com.i.boot.web.core.constant;

import com.i.boot.utils.exception.BusinessBaseException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:07
 * @description :
 */
@Getter
@AllArgsConstructor
public enum StatusEnum {
    /**
     * 可用
     */
    AVAILABLE("1", "可用"),
    /**
     * 禁用
     */
    DISABLED("0", "禁用");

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
        for (StatusEnum statusEnum : StatusEnum.values()) {
            if (Objects.equals(statusEnum.getCode(), code)) {
                return statusEnum.getMsg();
            }
        }
        return null;
    }
}
