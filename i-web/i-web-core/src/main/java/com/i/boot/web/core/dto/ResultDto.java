package com.i.boot.web.core.dto;

import cn.dev33.satoken.util.SaResult;
import org.slf4j.MDC;

/**
 * @author : hui
 * @date : Created in 2024/3/17 18:24
 * @description :
 */
public class ResultDto extends SaResult {

    private static final String TRACE_ID_KEY = "traceId";
    private static final String SERIAL_NUMBER_KEY = "serialNumber";

    public ResultDto() {
        super();
    }

    public ResultDto(int code, String msg, Object data) {
        super(code, msg, data);
    }

    /**
     * 成功
     *
     * @param data
     * @return
     */
    public static ResultDto success(Object data) {
        ResultDto saResult = new ResultDto(CODE_SUCCESS, "ok", data);
        saResult.put(TRACE_ID_KEY, MDC.get(SERIAL_NUMBER_KEY));
        return saResult;
    }

    public static ResultDto str(String data) {
        ResultDto saResult = new ResultDto(CODE_SUCCESS, "ok", data);
        saResult.put(TRACE_ID_KEY, MDC.get(SERIAL_NUMBER_KEY));
        return saResult;
    }

    /**
     * 成功
     *
     * @param data
     * @return
     */
    public static ResultDto success(String message, Object data) {
        ResultDto saResult = new ResultDto(SaResult.CODE_SUCCESS, message, data);
        saResult.put(TRACE_ID_KEY, MDC.get(SERIAL_NUMBER_KEY));
        return saResult;
    }

    /**
     * 失败
     *
     * @param code
     * @param msg
     * @return
     */
    public static ResultDto error(int code, String msg) {
        ResultDto saResult = new ResultDto(code, msg, (Object) null);
        saResult.put(TRACE_ID_KEY, MDC.get(SERIAL_NUMBER_KEY));
        return saResult;
    }

    /**
     * 失败
     *
     * @param code
     * @param msg
     * @return
     */
    public static ResultDto error(int code, String msg, Object data) {
        ResultDto saResult = new ResultDto(code, msg, data);
        saResult.put(TRACE_ID_KEY, MDC.get(SERIAL_NUMBER_KEY));
        return saResult;
    }

}
