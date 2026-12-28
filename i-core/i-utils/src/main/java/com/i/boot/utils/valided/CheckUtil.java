package com.i.boot.utils.valided;

import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.exception.BaseException;

import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2023/5/15 20:54
 * @description :
 */
public class CheckUtil {

    private static final Integer DEFAULT_CODE = 4000;

    /**
     * 为NULL则抛出异常
     *
     * @param para
     * @return
     */
    public static IsNullThrowFunction isNullThrow(Object para) {
        return CheckUtil.isNullThrow(DEFAULT_CODE, para);
    }

    public static IsNullThrowFunction isNullThrow(Integer code, Object para) {
        return (message) -> {
            if (Objects.isNull(para)) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 为NULL则抛出异常
     *
     * @param para
     * @return
     */
    public static IsNonNullThrowFunction isNonNullThrow(Object para) {
        return CheckUtil.isNonNullThrow(DEFAULT_CODE, para);
    }

    public static IsNonNullThrowFunction isNonNullThrow(Integer code, Object para) {
        return (message) -> {
            if (Objects.nonNull(para)) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 为空则抛出异常
     *
     * @param para
     * @return
     */
    public static StrIsEmptyThrowFunction isEmptyThrow(String para) {
        return CheckUtil.isEmptyThrow(DEFAULT_CODE, para);
    }

    public static StrIsEmptyThrowFunction isEmptyThrow(Integer code, String para) {
        return (message) -> {
            if (StrUtil.isEmpty(para)) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 为true则抛出异常
     *
     * @param para
     * @return
     */
    public static IsTrueThrowFunction isTrueThrow(Boolean para) {
        return CheckUtil.isTrueThrow(DEFAULT_CODE, para);
    }

    public static IsTrueThrowFunction isTrueThrow(Integer code, Boolean para) {
        return (message) -> {
            if (Objects.isNull(para) || para) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 为false则抛出异常
     *
     * @param para
     * @return
     */
    public static IsFalseThrowFunction isFalseThrow(Boolean para) {
        return CheckUtil.isFalseThrow(DEFAULT_CODE, para);
    }

    public static IsFalseThrowFunction isFalseThrow(Integer code, Boolean para) {
        return (message) -> {
            if (Objects.nonNull(para) && !para) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 等于
     *
     * @param para1
     * @param para2
     * @return
     */
    public static DefaultThrowFunction equalsThrow(String para1, String para2) {
        return CheckUtil.equalsThrow(DEFAULT_CODE, para1, para2);
    }

    public static DefaultThrowFunction equalsThrow(Integer code, String para1, String para2) {
        return (message) -> {
            if (Objects.equals(para1, para2)) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 不等于
     *
     * @param para1
     * @param para2
     * @return
     */
    public static DefaultThrowFunction notEqualsThrow(String para1, String para2) {
        return CheckUtil.notEqualsThrow(DEFAULT_CODE, para1, para2);
    }

    public static DefaultThrowFunction notEqualsThrow(Integer code, String para1, String para2) {
        return (message) -> {
            if (!Objects.equals(para1, para2)) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 大于
     *
     * @param num
     * @param compareNum
     * @return
     */
    public static DefaultThrowFunction gtThrow(Number num, Number compareNum) {
        return CheckUtil.gtThrow(DEFAULT_CODE, num, compareNum);
    }

    public static DefaultThrowFunction gtThrow(Integer code, Number num, Number compareNum) {
        return (message) -> {
            if (Objects.nonNull(num) && num.longValue() > compareNum.longValue()) {
                throw new BaseException(code, message);
            }
        };
    }


    /**
     * 大于等于
     *
     * @param num
     * @param compareNum
     * @return
     */
    public static DefaultThrowFunction gteThrow(Number num, Number compareNum) {
        return CheckUtil.gteThrow(DEFAULT_CODE, num, compareNum);
    }

    public static DefaultThrowFunction gteThrow(Integer code, Number num, Number compareNum) {
        return (message) -> {
            if (Objects.nonNull(num) && num.longValue() >= compareNum.longValue()) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 小于
     *
     * @param num
     * @param compareNum
     * @return
     */
    public static DefaultThrowFunction ltThrow(Number num, Number compareNum) {
        return CheckUtil.ltThrow(DEFAULT_CODE, num, compareNum);
    }

    public static DefaultThrowFunction ltThrow(Integer code, Number num, Number compareNum) {
        return (message) -> {
            if (Objects.nonNull(num) && num.longValue() < compareNum.longValue()) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * 小于等于
     *
     * @param num
     * @param compareNum
     * @return
     */
    public static DefaultThrowFunction lteThrow(Number num, Number compareNum) {
        return CheckUtil.lteThrow(DEFAULT_CODE, num, compareNum);
    }

    public static DefaultThrowFunction lteThrow(Integer code, Number num, Number compareNum) {
        return (message) -> {
            if (Objects.nonNull(num) && num.longValue() <= compareNum.longValue()) {
                throw new BaseException(code, message);
            }
        };
    }

    /**
     * if else 校验流程
     *
     * @param flag true、false
     * @return
     */
    public static IfOrElseHandlerFunction ifOrElseRun(boolean flag) {
        return (trueHandler, falseHandler) -> {
            if (flag) {
                trueHandler.run();
            } else {
                falseHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction StrNullRun(String para) {
        return (trueHandler) -> {
            if (StrUtil.isEmpty(para)) {
                trueHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction trueRun(Boolean flag) {
        return (trueHandler) -> {
            if (flag) {
                trueHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction gtRun(Number num, Number compareNum) {
        return (trueHandler) -> {
            if (Objects.nonNull(num) && num.longValue() > compareNum.longValue()) {
                trueHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction gteRun(Number num, Number compareNum) {
        return (trueHandler) -> {
            if (Objects.nonNull(num) && num.longValue() >= compareNum.longValue()) {
                trueHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction ltRun(Number num, Number compareNum) {
        return (trueHandler) -> {
            if (Objects.nonNull(num) && num.longValue() < compareNum.longValue()) {
                trueHandler.run();
            }
        };
    }

    public static DefaultHandlerFunction lteRun(Number num, Number compareNum) {
        return (trueHandler) -> {
            if (Objects.nonNull(num) && num.longValue() <= compareNum.longValue()) {
                trueHandler.run();
            }
        };
    }
}
