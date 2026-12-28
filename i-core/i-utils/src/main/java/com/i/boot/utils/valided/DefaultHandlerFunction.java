package com.i.boot.utils.valided;

/**
 * @author : hui
 * @date : Created in 2023/5/15 21:42
 * @description :
 */
@FunctionalInterface
public interface DefaultHandlerFunction {

    void ifOrElse(Runnable trueHandler);
}
