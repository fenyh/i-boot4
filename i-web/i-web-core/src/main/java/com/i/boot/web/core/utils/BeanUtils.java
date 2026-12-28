package com.i.boot.web.core.utils;

import cn.hutool.core.util.ReflectUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author : hui
 * @date : Created in 2024/4/1 17:00
 * @description :
 */
public class BeanUtils {

    public static <T> T toBean(Object source, Class<T> tClass) {
        if (Objects.isNull(source)) {
            return null;
        }
        T target = ReflectUtil.newInstanceIfPossible(tClass);
        org.springframework.beans.BeanUtils.copyProperties(source, target);
        return target;
    }

    public static <T> List<T> toList(List<?> source, Class<T> tClass) {
        if (Objects.isNull(source) || source.isEmpty()) {
            return new ArrayList<>();
        }
        return source.parallelStream()
                .map(item -> toBean(item, tClass))
                .collect(Collectors.toList());
    }
}
