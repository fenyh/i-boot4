package com.i.boot.utils.tuple;

import lombok.Getter;

/**
 * 一对
 *
 * @author 老码农
 * <p>
 * 2017-09-30 13:48:24
 */
@Getter
public class TupleTwo<T1, T2> extends Tuple<T1> {

    /**
     *
     */
    private static final long serialVersionUID = 8370774750834888215L;
    /**
     * -- GETTER --
     * 获取项目2
     *
     * @return
     */
    private final T2 item2;

    /**
     * 实例化 Pair
     *
     * @param item1 项目1
     * @param item2 项目2
     */
    public TupleTwo(T1 item1, T2 item2) {
        super(item1);
        this.item2 = item2;
    }

}
