package com.i.boot.utils.exception;

import java.io.Serial;

/**
 * @author : hui
 * @date : Created in 2024/5/24 23:14
 * @description : 框架校验异常，打印warn信息
 */
public class SystemBaseException extends BaseException {
    @Serial
    private static final long serialVersionUID = 2045190156153714657L;

    public SystemBaseException(String msg) {
        super(msg);
    }

    public SystemBaseException(String msg, String detailedMessage) {
        super(msg, detailedMessage);
    }

    public SystemBaseException(Integer code, String msg) {
        super(code, msg);
    }

    public SystemBaseException(Integer code, String msg, String detailedMessage) {
        super(code, msg, detailedMessage);
    }
}
