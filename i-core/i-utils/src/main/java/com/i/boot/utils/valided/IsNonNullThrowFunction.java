package com.i.boot.utils.valided;

/**
 * @author : hui
 * @date : Created in 2023/5/15 20:50
 * @description :
 */
@FunctionalInterface
public interface IsNonNullThrowFunction {

    void throwMessage(String message);
}
