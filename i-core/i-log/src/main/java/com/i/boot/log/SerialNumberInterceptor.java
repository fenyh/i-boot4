package com.i.boot.log;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.constant.ExcludePathPatternsConstant;
import com.i.boot.utils.http.JakartaServletUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * 日志流水号
 *
 * @author : hui
 * @date : Created in 2022/11/3
 * @description : 优先取客户端送的流水号，客户端未送则生成，使用hutool雪花算法
 */
@Slf4j
@Order(1)
@Component
public class SerialNumberInterceptor implements WebMvcConfigurer, HandlerInterceptor {

    /**
     * 流水号最大长度与合法字符，防止日志注入
     */
    private static final int MAX_SERIAL_NUMBER_LENGTH = 64;
    private static final Pattern SERIAL_NUMBER_PATTERN = Pattern.compile("^[A-Za-z0-9_\\-.]{1,64}$");

    @Override
    public void addInterceptors(final InterceptorRegistry registry) {
        registry.addInterceptor(this)
                .addPathPatterns("/**")
                .excludePathPatterns(ExcludePathPatternsConstant.EXCLUDE_PATH_PATTERNS).order(1);
    }

    @Override
    public boolean preHandle(final HttpServletRequest request, final HttpServletResponse response, final Object handler) throws Exception {
        final Map<String, String> headerMap = JakartaServletUtil.getHeaderMap(request);
        String serialNumber = headerMap.get("serialNumber");
        if (StrUtil.isEmpty(serialNumber) || !isValidSerialNumber(serialNumber)) {
            serialNumber = IdUtil.getSnowflakeNextIdStr();
        }
        MDC.put("serialNumber", serialNumber);
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    private boolean isValidSerialNumber(final String serialNumber) {
        return serialNumber.length() <= MAX_SERIAL_NUMBER_LENGTH
                && SERIAL_NUMBER_PATTERN.matcher(serialNumber).matches();
    }

    @Override
    public void afterCompletion(final HttpServletRequest request, final HttpServletResponse response, final Object handler, final Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
        MDC.remove("serialNumber");
    }

}
