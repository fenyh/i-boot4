package com.i.boot.utils.valided;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2022/6/23 09:59
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseRuntimeException extends RuntimeException {
    private static final long serialVersionUID = -3218742671744962693L;
    /**
     * 异常码
     */
    private Integer code;
    /**
     * 提示信息
     */
    private String msg;
    /**
     * 日志打印详细信息
     */
    private String detailedMessage;

    public BaseRuntimeException() {
    }

    public BaseRuntimeException(String msg) {
        super(msg);
        this.code = 5000;
        this.msg = msg;
        this.detailedMessage = msg;
    }

    public BaseRuntimeException(String msg, String detailedMessage) {
        super(msg);
        this.code = 5000;
        this.msg = msg;
        this.detailedMessage = detailedMessage;
    }

    public BaseRuntimeException(Integer code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
        this.detailedMessage = msg;
    }

    public BaseRuntimeException(Integer code, String msg, String detailedMessage) {
        super(detailedMessage);
        this.code = code;
        this.msg = msg;
        this.detailedMessage = detailedMessage;
    }
}
