package com.i.boot.utils.page;

import cn.hutool.core.util.PageUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : hui
 * @date : Created in 2023/6/7 21:07
 * @description :
 */
public class ListPageUtils {
    /**
     * 将一个列表按照指定的页大小分割成多个列表。
     *
     * @param list     原始列表，不能为空。
     * @param pageSize 每页的元素数量，必须为正数。
     * @param <T>      列表元素的类型。
     * @return 分割后的列表列表。
     * @throws IllegalArgumentException 如果list为null或pageSize非正数，则抛出此异常。
     */
    public static <T> List<List<T>> split(List<T> list, int pageSize) {
        if (list == null || pageSize <= 0) {
            throw new IllegalArgumentException("list must not be null and pageSize must be positive");
        }
        int totalPage = PageUtil.totalPage(list.size(), pageSize);
        List<List<T>> listList = new ArrayList<>();
        for (int i = 0; i < totalPage; i++) {
            int size = (i + 1) * pageSize;
            //最后页
            if (i == totalPage - 1) {
                listList.add(list.subList(i * pageSize, list.size()));
            } else {
                listList.add(list.subList(i * pageSize, size));
            }
        }
        return listList;

    }
}
