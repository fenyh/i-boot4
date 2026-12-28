package com.i.boot.service.monitor;

import cn.dev33.satoken.util.SaResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:05
 * @description :
 */
@RestControllerAdvice
public class GlobalExceptionConfig {

    @ExceptionHandler(Exception.class)
    public SaResult handleException(Exception e) {
        return SaResult.error(e.getMessage());
    }
}
