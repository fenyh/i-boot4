package com.i.boot.utils.exception;

import java.io.Serial;

/**
 * @author : hui
 * @date : Created in 2024/5/24 23:14
 * @description : 错误异常，打印error信息
 */
public class ErrorBaseException extends BaseException {
    @Serial
    private static final long serialVersionUID = 2045190156153714657L;

    public ErrorBaseException(String msg) {
        super(msg);
    }

    public ErrorBaseException(String msg, String detailedMessage) {
        super(msg, detailedMessage);
    }

    public ErrorBaseException(Integer code, String msg) {
        super(code, msg);
    }

    public ErrorBaseException(Integer code, String msg, String detailedMessage) {
        super(code, msg, detailedMessage);
    }
}
