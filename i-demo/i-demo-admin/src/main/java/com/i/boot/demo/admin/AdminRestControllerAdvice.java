package com.i.boot.demo.admin;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.lock.exception.LockFailureException;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.web.core.dto.ResultDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:05
 * @description :
 */
@RestControllerAdvice
@Slf4j
public class AdminRestControllerAdvice {

    @ExceptionHandler(LockFailureException.class)
    public SaResult handleException(LockFailureException e, HttpServletRequest request) {
        log.warn("请求地址:{},LockFailureException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.LOCK_FAILURE_EXCEPTION_MESSAGE.getCode(), ResultEnum.LOCK_FAILURE_EXCEPTION_MESSAGE.getMsg());
    }
}
