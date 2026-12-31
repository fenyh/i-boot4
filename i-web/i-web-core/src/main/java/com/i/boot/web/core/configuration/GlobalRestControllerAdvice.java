package com.i.boot.web.core.configuration;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.hutool.core.util.StrUtil;
import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;
import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.utils.exception.ErrorBaseException;
import com.i.boot.utils.exception.BaseException;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.utils.valided.BaseRuntimeException;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.web.core.dto.ResultDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import javax.crypto.BadPaddingException;
import java.util.List;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:05
 * @description :
 */
@RestControllerAdvice
@Slf4j
@Order(1000)
public class GlobalRestControllerAdvice {

    // ==================== 认证相关异常 ====================

    @ExceptionHandler(NotLoginException.class)
    public ResultDto handleNotLoginException(NotLoginException e, HttpServletRequest request) {
        log.warn("请求地址:{},NotLoginException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.LOGIN_INVALID_ERROR.getCode(), "登录已过期，请重新登录");
    }

    @ExceptionHandler(NotRoleException.class)
    public ResultDto handleNotRoleException(NotRoleException e, HttpServletRequest request) {
        log.warn("请求地址:{},NotRoleException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.NOT_PERMISSION_ERROR.getCode(), ResultEnum.NOT_PERMISSION_ERROR.getMsg());
    }

    @ExceptionHandler(NotPermissionException.class)
    public ResultDto handleNotPermissionException(NotPermissionException e, HttpServletRequest request) {
        log.warn("请求地址:{},NotPermissionException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.NOT_PERMISSION_ERROR.getCode(), ResultEnum.NOT_PERMISSION_ERROR.getMsg());
    }

    @ExceptionHandler(DisableServiceException.class)
    public ResultDto handleDisableServiceException(DisableServiceException e, HttpServletRequest request) {
        log.warn("请求地址:{},DisableServiceException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.DISABLE_SERVICE_EXCEPTION.getCode(),
                ResultEnum.DISABLE_SERVICE_EXCEPTION.getMsg());
    }

    // ==================== 自定义异常 ====================

    @ExceptionHandler(BaseException.class)
    public ResultDto handleUBaseException(BaseException e, HttpServletRequest request) {
        log.warn("请求地址:{},UBaseException:{}", request.getRequestURI(), e.getDetailedMessage(), e);
        return ResultDto.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(BaseRuntimeException.class)
    public ResultDto handleUException(BaseRuntimeException e, HttpServletRequest request) {
        log.warn("请求地址:{},UException:{}", request.getRequestURI(), e.getDetailedMessage(), e);
        return ResultDto.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(SystemBaseException.class)
    public ResultDto handleUSystemException(SystemBaseException e, HttpServletRequest request) {
        log.error("请求地址:{},USystemException:", request.getRequestURI(), e);
        return ResultDto.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(BusinessBaseException.class)
    public ResultDto handleUBusinessException(BusinessBaseException e, HttpServletRequest request) {
        log.warn("请求地址:{},UBusinessException:", request.getRequestURI(), e);
        return ResultDto.error(e.getCode(), e.getMsg());
    }

    @ExceptionHandler(ErrorBaseException.class)
    public ResultDto handleUErrorException(ErrorBaseException e, HttpServletRequest request) {
        log.error("请求地址:{},UErrorException:", request.getRequestURI(), e);
        return ResultDto.error(e.getCode(), e.getMsg());
    }

    // ==================== 请求参数异常 ====================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResultDto handleHttpMessageNotReadableException(HttpMessageNotReadableException e,
                                                          HttpServletRequest request) {
        log.warn("请求地址:{},HttpMessageNotReadableException:{}", request.getRequestURI(), e.getMessage(), e);
        if (e.getCause() instanceof InvalidFormatException formatException) {
            List<JacksonException.Reference> references = formatException.getPath();
            String message = null;
            if (references != null && !references.isEmpty()) {
                String fieldName = references.getFirst().getPropertyName();
                message = StrUtil.format("参数{}格式错误", fieldName);
            } else {
                message = "请求参数格式错误";
            }
            return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), message);
        }

        if (e.getCause() instanceof StreamReadException || e.getCause() instanceof MismatchedInputException) {
            return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "JSON格式错误");
        }
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "请求参数解析错误");
    }

    @ExceptionHandler(BindException.class)
    public ResultDto handleBindException(BindException e, HttpServletRequest request) {
        log.warn("请求地址:{},BindException:{}", request.getRequestURI(), e.getMessage(), e);
        StringBuilder detailMessage = new StringBuilder();
        for (ObjectError objectError : e.getAllErrors()) {
            if (!detailMessage.isEmpty()) {
                detailMessage.append(";\n");
            }
            detailMessage.append(objectError.getDefaultMessage());
        }
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), detailMessage.toString());
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultDto handleMethodArgumentNotValidException(MethodArgumentNotValidException e,
                                                          HttpServletRequest request) {
        log.warn("请求地址:{},MethodArgumentNotValidException:{}", request.getRequestURI(), e.getMessage(), e);
        StringBuilder detailMessage = new StringBuilder();
        for (ObjectError objectError : e.getBindingResult().getAllErrors()) {
            if (!detailMessage.isEmpty()) {
                detailMessage.append(";\n");
            }
            detailMessage.append(objectError.getDefaultMessage());
        }
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), detailMessage.toString());
    }

    // ==================== 文件上传异常 ====================

    @ExceptionHandler(MultipartException.class)
    public ResultDto handleMultipartException(MultipartException e, HttpServletRequest request) {
        log.warn("请求地址:{},MultipartException:{}", request.getRequestURI(), e.getMessage(), e);
        if (e instanceof MaxUploadSizeExceededException) {
            return ResultDto.error(ResultEnum.FILE_SIZE_ERROR.getCode(), ResultEnum.FILE_SIZE_ERROR.getMsg());
        }
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "文件上传失败");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResultDto handleMissingServletRequestPartException(MissingServletRequestPartException e,
                                                             HttpServletRequest request) {
        log.warn("请求地址:{},MissingServletRequestPartException:{}", request.getRequestURI(), e.getMessage(), e);
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "缺少请求参数");
    }

    // ==================== 数据库异常 ====================

    @ExceptionHandler(DataAccessException.class)
    public ResultDto handleDataAccessException(DataAccessException e, HttpServletRequest request) {
        log.error("请求地址:{},DataAccessException:", request.getRequestURI(), e);
        if (e instanceof DataIntegrityViolationException) {
            return ResultDto.error(ResultEnum.DATA_INTEGRITY_VIOLATION_EXCEPTION.getCode(), "数据完整性错误");
        }
        return ResultDto.error(ResultEnum.U_ERROR.getCode(), "数据库操作失败");
    }

    // ==================== 其他运行时异常 ====================

    @ExceptionHandler(RuntimeException.class)
    public ResultDto handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 处理特殊的运行时异常
        if (e.getCause() instanceof BadPaddingException) {
            log.warn("请求地址:{},BadPaddingException:", request.getRequestURI(), e);
            return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "数据解密失败");
        }

        if (e instanceof OpenApiResourceNotFoundException) {
            log.warn("请求地址:{},OpenApiResourceNotFoundException:", request.getRequestURI(), e);
            return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "资源不存在");
        }

        // 遍历完整异常链，查找业务异常（处理 AOP 代理等多层包装场景）
        Throwable cause = e.getCause();
        while (cause != null) {
            if (cause instanceof BusinessBaseException uBusinessException) {
                log.warn("请求地址:{},UBusinessException:", request.getRequestURI(), e);
                return ResultDto.error(uBusinessException.getCode(), uBusinessException.getMsg());
            }
            cause = cause.getCause();
        }

        // 其他运行时异常
        log.error("请求地址:{},RuntimeException:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.U_ERROR.getCode(), ResultEnum.U_ERROR.getMsg());
    }

    // ==================== 系统异常 ====================

    @ExceptionHandler(java.lang.Exception.class)
    public ResultDto handleException(java.lang.Exception e, HttpServletRequest request) {
        if (e instanceof HttpRequestMethodNotSupportedException) {
            log.warn("请求地址:{},HttpRequestMethodNotSupportedException:", request.getRequestURI(), e);
            return ResultDto.error(ResultEnum.METHOD_NOT_SUPPORTED_ERROR.getCode(),
                    ResultEnum.METHOD_NOT_SUPPORTED_ERROR.getMsg());
        }

        log.error("请求地址:{},Exception:", request.getRequestURI(), e);
        return ResultDto.error(ResultEnum.FAIL.getCode(), ResultEnum.FAIL.getMsg());
    }

    // ==================== 新增异常处理方法 ====================

    @ExceptionHandler(ConstraintViolationException.class)
    public ResultDto handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        log.warn("请求地址:{},ConstraintViolationException:{}", request.getRequestURI(), e.getMessage(), e);
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "请求参数校验失败");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResultDto handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("请求地址:{},IllegalArgumentException:{}", request.getRequestURI(), e.getMessage(), e);
        return ResultDto.error(ResultEnum.PARA_ERROR.getCode(), "请求参数错误");
    }
}
