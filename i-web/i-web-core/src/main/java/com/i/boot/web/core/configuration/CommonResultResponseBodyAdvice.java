package com.i.boot.web.core.configuration;

import cn.dev33.satoken.util.SaResult;
import com.i.boot.utils.json.JsonUtil;
import com.i.boot.web.core.annotation.IgnoreCommonResult;
import com.i.boot.web.core.dto.ResultDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * 全局统一报文格式化
 * <p>
 * 放行规则：
 * 1，标注 {@link IgnoreCommonResult} 的类或方法
 * 2，actuator / springdoc / druid 等基础设施路径（按请求路径判断）
 * 3，二进制与流式响应体（byte[]、Resource、StreamingResponseBody 等），避免破坏文件下载
 *
 * @author : hui
 * @date : Created in 2022/6/23 10:08
 */
@Slf4j
@Configuration
@RestControllerAdvice
public class CommonResultResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    /**
     * 需要放行的请求路径关键字（基础设施端点）
     */
    private static final String[] EXCLUDE_PATH_KEYWORDS = {
            "/springdoc",     // Swagger文档
            "/api-docs",      // API文档
            "/druid",         // Druid监控
            "/actuator",      // Spring Boot Actuator
            "/error"          // 错误页
    };

    @Override
    public boolean supports(MethodParameter returnType, @NotNull Class<? extends HttpMessageConverter<?>> converterType) {
        // 检查方法是否有忽略注解
        if (returnType.hasMethodAnnotation(IgnoreCommonResult.class)) {
            return false;
        }

        // 检查类是否有忽略注解
        if (returnType.getMethod() != null) {
            IgnoreCommonResult classAnnotation = returnType.getMethod().getDeclaringClass().getAnnotation(IgnoreCommonResult.class);
            if (classAnnotation != null) {
                return false;
            }
        }

        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, @NotNull MethodParameter returnType, @NotNull MediaType selectedContentType,
                                  @NotNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  @NotNull ServerHttpRequest request, @NotNull ServerHttpResponse response) {
        // 基础设施路径直接放行
        String path = request.getURI().getPath();
        for (String keyword : EXCLUDE_PATH_KEYWORDS) {
            if (path.contains(keyword)) {
                return body;
            }
        }

        // 已包装或无需包装的响应体直接放行
        if (body == null
                || body instanceof ResultDto
                || body instanceof SaResult
                || body instanceof byte[]
                || body instanceof Resource
                || body instanceof StreamingResponseBody
                || body instanceof SseEmitter) {
            return body;
        }

        // String 由 StringHttpMessageConverter 处理，需序列化为 JSON 字符串以保证报文结构一致
        if (body instanceof String) {
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return JsonUtil.obj2String(ResultDto.success(body));
        }

        return ResultDto.success(body);
    }
}
