package com.i.boot.utils.exception;

import java.io.Serial;

/**
 * @author : hui
 * @date : Created in 2024/5/24 23:14
 * @description : 业务异常，打印warn信息
 */
public class BusinessBaseException extends BaseException {
    @Serial
    private static final long serialVersionUID = 2045190156153714657L;

    public BusinessBaseException(String msg) {
        super(msg);
    }

    public BusinessBaseException(String msg, String detailedMessage) {
        super(msg, detailedMessage);
    }

    public BusinessBaseException(Integer code, String msg) {
        super(code, msg);
    }

    public BusinessBaseException(Integer code, String msg, String detailedMessage) {
        super(code, msg, detailedMessage);
    }
}
