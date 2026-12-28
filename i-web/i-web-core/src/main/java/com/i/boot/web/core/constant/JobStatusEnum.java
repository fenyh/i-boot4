package com.i.boot.web.core.constant;

import com.i.boot.utils.exception.BusinessBaseException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2024/9/20 下午10:14
 * @description :
 */
@Getter
@AllArgsConstructor
public enum JobStatusEnum {
    /**
     * 可用
     */
    RUNNING("RUNNING", "运行中"),

    FAIL("FAIL", "失败"),
    /**
     * 禁用
     */
    SUCCESS("SUCCESS", "成功");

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
        for (JobStatusEnum statusEnum : JobStatusEnum.values()) {
            if (Objects.equals(statusEnum.getCode(), code)) {
                return statusEnum.getMsg();
            }
        }
        return null;
    }
}
