package com.i.boot.utils.exception;


import com.i.boot.utils.valided.BaseRuntimeException;

/**
 * @author : hui
 * @date : Created in 2022/6/23 09:59
 * @description :
 */
public class BaseException extends BaseRuntimeException {
    private static final long serialVersionUID = -3218742671744962693L;

    public BaseException(String msg) {
        super(msg);
    }

    public BaseException(String msg, String detailedMessage) {
        super(msg, detailedMessage);
    }

    public BaseException(Integer code, String msg) {
        super(code, msg);
    }

    public BaseException(Integer code, String msg, String detailedMessage) {
        super(code, msg, detailedMessage);
    }
}
