package com.i.boot.admin.starter.configuration;

import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.service.SessionContext;
import com.i.boot.utils.http.IpUtils;
import com.i.boot.utils.json.JsonUtil;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.i.boot.system.base.domain.SysOperationLog;
import com.i.boot.system.base.service.SysOperationLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2022/7/5 15:28
 * @description : 操作日志拦截器
 */
@Aspect
@Component
@Slf4j
public class OperationLogAspect {

    @Resource
    private SysOperationLogService sysOperationLogService;

    @Resource
    private HttpServletRequest httpServletRequest;

    @Resource
    private SessionContext sessionContext;
    /**
     * 统计请求的处理时间
     */
    private TransmittableThreadLocal<Long> startTime = new TransmittableThreadLocal<>();

    /**
     * 拦截LoginLog注解
     */
    @Pointcut("@annotation(com.i.boot.admin.starter.annotation.OperationLog)")
    public void logPointCut() {

    }

    @Before("logPointCut()")
    public void before() {
        startTime.set(System.currentTimeMillis());
    }

    @AfterReturning(value = "logPointCut()", returning = "object")
    public void doAfterReturning(JoinPoint joinPoint, Object object) {
        try {
            long time = startTime.get() == null ? 0L : startTime.get();
            saveLoginLog(joinPoint, object, null, System.currentTimeMillis() - time);
        } catch (Exception e) {
            log.error("登陆日志异常：", e);
        } finally {
            startTime.remove();
        }
    }

    @AfterThrowing(value = "logPointCut()", throwing = "e")
    public void throwing(JoinPoint joinPoint, Throwable e) {
        try {
            long time = startTime.get() == null ? 0L : startTime.get();
            saveLoginLog(joinPoint, null, e.getMessage(), System.currentTimeMillis() - time);
        } catch (Exception ex) {
            log.error("登陆日志异常：", ex);
        } finally {
            startTime.remove();
        }
    }

    private void saveLoginLog(JoinPoint joinPoint, Object object, String e, long timeInterval) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog apiOperation = method.getAnnotation(OperationLog.class);

        //请求的参数
        Object[] args = joinPoint.getArgs();
        Object[] arguments = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof ServletRequest || args[i] instanceof ServletResponse || args[i] instanceof MultipartFile) {
                //ServletRequest不能序列化，从入参里排除，否则报异常：java.lang.IllegalStateException: It is illegal to call this method if the current request is not in asynchronous mode (i.e. isAsyncStarted() returns false)
                //ServletResponse不能序列化 从入参里排除，否则报异常：java.lang.IllegalStateException: getOutputStream() has already been called for this response
                continue;
            }
            arguments[i] = args[i];
        }
        String params;
        try {
            params = JsonUtil.obj2String(arguments);
        } catch (Exception exception) {
            params = Arrays.toString(arguments);
        }
        SysOperationLog sysOperationLog = new SysOperationLog();
        sysOperationLog.setModuleName(apiOperation.moduleName());
        sysOperationLog.setRequestUri(httpServletRequest.getRequestURI());
        sysOperationLog.setRequestMethod(httpServletRequest.getMethod());
        sysOperationLog.setOpMethod(StrUtil.format("{}.{}", signature.getDeclaringTypeName(), signature.getMethod().getName()));
        sysOperationLog.setRequestParam(params);
        sysOperationLog.setRespValue(e == null ? JsonUtil.obj2String(object) : e);
        sysOperationLog.setRespStatus(e == null ? "成功" : "失败");
        sysOperationLog.setTimeConsuming(timeInterval);
        sysOperationLog.setIp(IpUtils.getIpAddr(httpServletRequest));
        sysOperationLog.setOperationType(apiOperation.operation() == OperationLogEnum.CUSTOM ? apiOperation.name() : apiOperation.operation().getValue());
        sysOperationLog.setOperationUserName(sessionContext.getUserInfo().getUserName());
        sysOperationLog.setOperationUserId(sessionContext.getUserInfo().getId());
        sysOperationLog.setCreateTime(new Date());
        //保存操作日志
        sysOperationLogService.save(sysOperationLog);
    }
}
