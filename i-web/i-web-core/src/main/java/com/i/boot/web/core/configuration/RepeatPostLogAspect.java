package com.i.boot.web.core.configuration;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.i.boot.cache.Cache;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.web.core.annotation.RepeatPost;
import com.i.boot.web.core.constant.ResultEnum;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * @author : hui
 * @date : Created in 2022/7/5 15:28
 * @description : 防止重复提交
 */
@Aspect
@Component
@Slf4j
public class RepeatPostLogAspect {

    private final static String REPEAT_POST = "REPEAT_POST:";

    @Resource
    private Cache iCache;

    /**
     * 拦截LoginLog注解
     */
    @Pointcut("@annotation(com.i.boot.web.core.annotation.RepeatPost)")
    public void repeatPostPointCut() {
    }

    @Around("repeatPostPointCut()")
    public Object doAfterReturning(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        // 获取执行方法
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        // 获取防重复提交注解
        RepeatPost annotation = method.getAnnotation(RepeatPost.class);
        Object[] args = joinPoint.getArgs();
        String requestUri = request.getRequestURI();
        String name = method.getName();
        long time = annotation.time();
        String key = StrUtil.join("&", requestUri, name, args);
        String redisKey = MD5.create().digestHex(StrUtil.format("{}{}", REPEAT_POST, key));
        Boolean success = iCache.setStringIfAbsent(redisKey, "1", time);
        if (!success) {
            throw new SystemBaseException(ResultEnum.REPEAT_ERROR.getCode(), annotation.message());
        }

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // 业务执行失败时释放防重键，避免用户在 TTL 内无法重试
            iCache.del(redisKey);
            throw e;
        }
    }

}
