package com.i.boot.utils.tuple;

import lombok.Getter;

import java.io.Serializable;

/**
 * 单个
 *
 * @author 老码农
 * <p>
 * 2017-09-30 13:45:30
 */
@Getter
public class Tuple<T1> implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = -4340953436576826848L;
    /**
     * -- GETTER --
     * 获取项目1
     *
     * @return
     */
    private final T1 item1;

    /**
     * 实例化 Unit 类
     *
     * @param item1 项目1
     */
    public Tuple(T1 item1) {
        this.item1 = item1;
    }

}
