package com.i.boot.api.starter.limit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : hui
 * @date : Created in 2024/8/9 下午10:51
 * @description :
 */
@Getter
@AllArgsConstructor
public enum SentinelTypeEnum {

    HOT("HOT"),
    OUT("OUT");
    private final String type;
}
