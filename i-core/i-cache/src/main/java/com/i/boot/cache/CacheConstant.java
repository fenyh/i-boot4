package com.i.boot.cache;

import java.util.concurrent.TimeUnit;

/**
 * @author : hui
 * date : 2024/11/8 09:32
 * description :
 */
public class CacheConstant {

    /**
     * 默认缓存十分钟
     */
    public static final Long TEN_MINUTES = 10L;
    /**
     * 30分钟
     */
    public static final Long THIRTY_MINUTES = 30L;

    /**
     * 1小时
     */
    public static final Long ONE_HOUR = 60L;

    /**
     * 默认单位分钟
     */
    public static final TimeUnit TIME_UNIT_MINUTES = TimeUnit.MINUTES;

    /**
     * 秒钟
     */
    public static final TimeUnit TIME_UNIT_SECONDS = TimeUnit.SECONDS;

    /**
     * 毫秒
     */
    public static final TimeUnit TIME_UNIT_MILLISECONDS = TimeUnit.MILLISECONDS;

    /**
     * 小时
     */
    public static final TimeUnit TIME_UNIT_HOURS = TimeUnit.HOURS;
}
