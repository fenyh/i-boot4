package com.i.boot.utils.valided;

/**
 * @author : hui
 * @date : Created in 2023/5/15 21:42
 * @description :
 */
@FunctionalInterface
public interface IfOrElseHandlerFunction {

    void ifOrElse(Runnable trueHandler, Runnable falseHandler);
}
