package com.i.boot.utils.tuple;

import lombok.Getter;

/**
 * 五个项目
 *
 * @author 老码农
 * <p>
 * 2017-09-30 13:55:52
 */
@Getter
public class TupleFive<T1, T2, T3, T4, T5> extends TupleFour<T1, T2, T3, T4> {

    /**
     *
     */
    private static final long serialVersionUID = -2413503833222832933L;
    /**
     * -- GETTER --
     * 获取项目5
     *
     * @return
     */
    private final T5 item5;

    /**
     * @param item1
     * @param item2
     * @param item3
     * @param item4
     * @param item5
     */
    public TupleFive(T1 item1, T2 item2, T3 item3, T4 item4, T5 item5) {
        super(item1, item2, item3, item4);
        this.item5 = item5;
    }

}
