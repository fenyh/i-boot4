package com.i.boot.web.core.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Actuator 端点 HTTP Basic 认证过滤器。
 * <p>
 * 与登录态(sa-token)解耦：监控端(Spring Boot Admin Server)轮询 actuator 时
 * 使用客户端注册元数据 user.name/user.password 携带的凭据完成认证，
 * 因此开启本过滤不会影响监控展示。
 *
 * @author : hui
 * date : 2026/8/23
 */
public class ActuatorBasicAuthFilter extends OncePerRequestFilter {

    private static final String BASIC_PREFIX = "Basic ";

    private final byte[] expectedCredentials;

    public ActuatorBasicAuthFilter(ActuatorAuthProperties properties) {
        this.expectedCredentials = (properties.getUsername() + ":" + properties.getPassword())
                .getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.regionMatches(true, 0, BASIC_PREFIX, 0, BASIC_PREFIX.length())
                && matches(authorization.substring(BASIC_PREFIX.length()).trim())) {
            filterChain.doFilter(request, response);
            return;
        }
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BASIC_PREFIX + "realm=\"actuator\"");
        response.sendError(HttpStatus.UNAUTHORIZED.value());
    }

    /**
     * 常量时间比较，避免时序攻击
     */
    private boolean matches(String base64Credentials) {
        try {
            byte[] provided = Base64.getDecoder().decode(base64Credentials);
            return MessageDigest.isEqual(expectedCredentials, provided);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
