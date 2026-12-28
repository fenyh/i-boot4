package com.i.boot.web.core.configuration;

import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.http.Ip2RegionUtils;
import com.i.boot.utils.http.IpUtils;
import com.i.boot.utils.json.JsonUtil;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.StandardMultipartHttpServletRequest;

import java.lang.reflect.Method;

/**
 * Optimized request log aspect to reduce potential performance issues and enhance security.
 */
@Slf4j
@Aspect
@Component
public class RequestLogAspect {
    private static final Logger logger = LoggerFactory.getLogger(RequestLogAspect.class);
    /**
     * 日志内容最大长度，避免大报文撑爆日志
     */
    private static final int MAX_LOG_LENGTH = 2000;
    private final ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Pointcut("@annotation(io.swagger.v3.oas.annotations.Operation)")
    public void logPointCut() {
    }

    @Before("logPointCut()")
    public void before() {
        startTime.set(System.currentTimeMillis());
    }

    @AfterReturning(value = "logPointCut()", returning = "object")
    public void doAfterReturning(JoinPoint joinPoint, Object object) {
        logRequest(joinPoint, object, null);
    }

    @AfterThrowing(value = "logPointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Throwable e) {
        logRequest(joinPoint, null, e);
    }

    private void logRequest(JoinPoint joinPoint, Object result, Throwable e) {
        try {
            long time = startTime.get() == null ? 0L : startTime.get();
            printLog(joinPoint, result, time, e);
        } finally {
            startTime.remove();
        }
    }

    private void printLog(JoinPoint joinPoint, Object result, Long time, Throwable e) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Operation apiOperation = method.getAnnotation(Operation.class);
            String operation = apiOperation != null ? apiOperation.summary() : "";
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = signature.getName();
            String ip = retrieveClientIp();
            String ipAddr = StrUtil.isEmpty(ip) ? "" : Ip2RegionUtils.getIpAddrStr(ip);
            String url = retrieveRequestUrl();
            Object[] args = joinPoint.getArgs();
            Object[] filteredArguments = filterSensitiveArgs(args);
            String params = truncate(JsonUtil.obj2String(filteredArguments));
            String responseContent = result != null ? truncate(JsonUtil.obj2String(result)) : "";
            time = System.currentTimeMillis() - time;
            if (e == null) {
                logger.info(buildLogMessage(operation, ip, ipAddr, url, className, methodName, params, responseContent, time));
            } else {
                logger.info(buildErrorLogMessage(operation, ip, ipAddr, url, className, methodName, params, time, e));
            }
        } catch (Exception loggingException) {
            logger.error("日志记录过程中发生异常: {}", loggingException.getMessage(), loggingException);
        }
    }

    private String retrieveClientIp() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        return requestAttributes instanceof ServletRequestAttributes ?
                IpUtils.getIpAddr(((ServletRequestAttributes) requestAttributes).getRequest()) : "Unknown IP";
    }

    private String retrieveRequestUrl() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        return requestAttributes instanceof ServletRequestAttributes ?
                ((ServletRequestAttributes) requestAttributes).getRequest().getRequestURI() : "Unknown URL";
    }

    private Object[] filterSensitiveArgs(Object[] args) {
        Object[] filteredArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            if (!(args[i] instanceof ServletRequest ||
                    args[i] instanceof ServletResponse ||
                    args[i] instanceof MultipartFile ||
                    args[i] instanceof MultipartFile[] ||
                    args[i] instanceof StandardMultipartHttpServletRequest ||
                    args[i] instanceof StandardMultipartHttpServletRequest[])) {
                filteredArgs[i] = args[i];
            }
        }
        return filteredArgs;
    }

    private String truncate(String content) {
        if (content == null || content.length() <= MAX_LOG_LENGTH) {
            return content;
        }
        return content.substring(0, MAX_LOG_LENGTH) + "...(truncated)";
    }

    private String buildLogMessage(String operation, String ip, String ipAddr, String url, String className, String methodName,
                                   String params, String responseContent, long time) {
        return String.format("接口:%s\nIP:%s\n地区:%s\n地址:%s\n方法:%s.%s\n参数:%s\n响应:%s\n耗时:%dms",
                operation, ip, ipAddr, url, className, methodName, params, responseContent, time);
    }

    private String buildErrorLogMessage(String operation, String ip, String ipAddr, String url, String className, String methodName,
                                        String params, long time, Throwable e) {
        return String.format("接口:%s\nIP:%s\n地区:%s\n地址:%s\n方法:%s.%s\n参数:%s\n耗时:%dms\n异常:%s",
                operation, ip, ipAddr, url, className, methodName, params, time, e.getMessage());
    }
}