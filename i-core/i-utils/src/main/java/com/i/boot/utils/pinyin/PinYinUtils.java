package com.i.boot.utils.pinyin;

import cn.hutool.extra.pinyin.PinyinUtil;

/**
 * @author : hui
 * @date : Created in 2023/5/17 11:37
 * @description :
 */
public class PinYinUtils {

    /**
     * @param hz 汉字
     * @return 小写，拼音完整
     */
    public static String getPinyin(String hz) {

        return PinyinUtil.getPinyin(hz, "");
    }

    /**
     * @param hz 汉字
     * @return 大学拼音完整
     */
    public static String getPinyinUpperCase(String hz) {
        return PinyinUtil.getPinyin(hz, "").toUpperCase();
    }


    /**
     * @param hz 中文汉字
     * @return 首字母，小写
     */
    public static String getFirstLetter(String hz) {
        return PinyinUtil.getFirstLetter(hz, "");
    }

    /**
     * @param hz 中文汉字
     * @return 首字母，大写
     */
    public static String getFirstLetterUpperCase(String hz) {
        return PinyinUtil.getFirstLetter(hz, "").toUpperCase();
    }

}
