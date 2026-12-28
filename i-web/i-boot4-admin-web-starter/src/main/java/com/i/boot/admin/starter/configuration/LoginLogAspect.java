package com.i.boot.admin.starter.configuration;

import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.annotation.LoginLog;
import com.i.boot.admin.starter.dto.SysLoginUserInDto;
import com.i.boot.admin.starter.service.SessionContext;
import com.i.boot.utils.http.IpUtils;
import com.i.boot.web.core.constant.LoginLogEnum;
import com.i.boot.system.base.domain.SysLoginLog;
import com.i.boot.system.base.service.SysLoginLogService;
import eu.bitwalker.useragentutils.UserAgent;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import com.alibaba.ttl.TransmittableThreadLocal;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/7/5 15:28
 * @description : 登录日志拦截器
 */
@Aspect
@Component
@Slf4j
public class LoginLogAspect {

    @Resource
    private SysLoginLogService sysLoginLogService;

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
    @Pointcut("@annotation(com.i.boot.admin.starter.annotation.LoginLog)")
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
            saveLoginLog(joinPoint, null, System.currentTimeMillis() - time);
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
            saveLoginLog(joinPoint, e.getLocalizedMessage(), System.currentTimeMillis() - time);
        } catch (Exception ex) {
            log.error("登陆日志异常：", ex);
        } finally {
            startTime.remove();
        }
    }

    private void saveLoginLog(JoinPoint joinPoint, String e, long timeInterval) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        LoginLog apiOperation = method.getAnnotation(LoginLog.class);
        SysLoginLog loginLogDo = new SysLoginLog();
        if (Objects.equals(LoginLogEnum.LOGIN.getValue(), apiOperation.operation().getValue())) {
            SysLoginUserInDto inDto = (SysLoginUserInDto) (joinPoint.getArgs())[1];
            loginLogDo.setLoginUserName(inDto.getUserName());
        }
        String agent = httpServletRequest.getHeader("User-Agent");
        UserAgent userAgent = UserAgent.parseUserAgentString(agent);
        loginLogDo.setBrowser(userAgent.getBrowser().getName());
        loginLogDo.setOperatingSystem(userAgent.getOperatingSystem().getName());
        loginLogDo.setLoginStatus(e == null ? "成功" : "失败");
        String info = StrUtil.format("{}{}", apiOperation.operation().getValue(), "成功");
        //String infoError = StrUtil.format("{}{}:{}", apiOperation.operation().getValue(), "失败", e);
        loginLogDo.setOperatingInfo(e == null ? info : e);
        loginLogDo.setIp(IpUtils.getIpAddr(httpServletRequest));
        loginLogDo.setCreateTime(new Date());
        loginLogDo.setTimeConsuming(timeInterval);
        sysLoginLogService.save(loginLogDo);
    }
}
