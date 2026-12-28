package com.i.boot.api.starter.configuration;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.i.boot.api.starter.annotation.IgnoreHeaderPlayback;
import com.i.boot.cache.Cache;
import com.i.boot.utils.constant.ExcludePathPatternsConstant;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.utils.wapper.BodyReaderRequestWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/11/3
 * @description : 防重放
 */
@Slf4j
@Order(200)
@Configuration
@ConditionalOnProperty(name = "i-boot.safe.en_play_back", havingValue = "true", matchIfMissing = false)
public class PlaybackInterceptor implements WebMvcConfigurer, HandlerInterceptor {

    private static final long TIME_DIFF = 1000 * 60 * 5L;

    private static final String REPEAT_NONCE = "REPEAT_NONCE:";

    @Resource
    private Cache iCache;

    @Value("${i-boot.safe.en_play_back:false}")
    private Boolean enPlayBack;
    @Value("${i-boot.safe.en_play_back_time:false}")
    private Boolean enPlayBackTime;
    @Value("${i-boot.safe.en_play_back_nonce:false}")
    private Boolean enPlayBackNonce;
    @Value("${i-boot.safe.en_play_back_sign:false}")
    private Boolean enPlayBackSign;
    @Value("${i-boot.safe.play_back_sign_secret:}")
    private String playBackSignSecret;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this)
                .addPathPatterns("/**")
                .excludePathPatterns(ExcludePathPatternsConstant.EXCLUDE_PATH_PATTERNS);
    }

    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        //请求头配置总开关
        if (!enPlayBack) {
            return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        Method method = handlerMethod.getMethod();

        boolean annotationPresent = method.isAnnotationPresent(IgnoreHeaderPlayback.class);

        if (annotationPresent) {
            return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        annotationPresent = method.getDeclaringClass().isAnnotationPresent(IgnoreHeaderPlayback.class);

        if (annotationPresent) {
            return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        // GET请求无需做防重放
        boolean isGetMethod = "GET".equalsIgnoreCase(request.getMethod());
        if (isGetMethod) {
            return HandlerInterceptor.super.preHandle(request, response, handler);
        }
        //校验时间戳，请你求时间不能超过5分钟
        String timestamp = request.getHeader("timestamp");
        if (enPlayBackTime && StrUtil.isEmpty(timestamp)) {
            throw new SystemBaseException(3210, "请求参数timestamp不能为空", "请求头timestamp参数校验不通过");
        }

        long timestampMs = Convert.toLong(timestamp, 0L);
        long time = System.currentTimeMillis() - timestampMs;

        //只处理5分钟内的请求
        if (enPlayBackTime && (timestampMs <= 0 || Math.abs(time) > TIME_DIFF)) {
            throw new SystemBaseException(3210, "请求参数校验不通过", "请求头timestamp参数校验不通过");
        }

        //校验随机参数，一次一分钟只能用一个随机参数
        String nonce = request.getHeader("nonce");
        if (enPlayBackNonce && StrUtil.isEmpty(nonce)) {
            throw new SystemBaseException(3210, "请求参数nonce不能为空", "请求头nonce参数校验不通过");
        }

        if (enPlayBackNonce) {
            String redisKey = StrUtil.format("{}{}", REPEAT_NONCE, nonce);
            Boolean success = iCache.setStringIfAbsent(redisKey, "1", 60L);
            if (Objects.isNull(success) || !success) {
                throw new SystemBaseException(3211, "请勿重复操作", "");
            }
        }


        //校验签名
        //POST签名规则：请求头参数+BODY参数，使用 HmacSHA256 计算签名
        String signSer = null;
        boolean isPostMethod = "POST".equalsIgnoreCase(request.getMethod());
        if (enPlayBackSign && isPostMethod) {
            if (request instanceof BodyReaderRequestWrapper bodyReaderRequestWrapper) {
                String bodyString = bodyReaderRequestWrapper.getBodyString(request);
                signSer = getSign(bodyString, request);
            } else {
                return HandlerInterceptor.super.preHandle(request, response, handler);
            }
        }

       /* // get请求无需做防重放
         if (isGetMethod) {
            String s = MapUtil.sortJoin(getParams(request), "&", "=", true);
            signSer = getSign(s, request);
        }*/

        String sign = request.getHeader("sign");
        if (enPlayBackSign && (sign == null || !sign.equalsIgnoreCase(signSer))) {
            throw new SystemBaseException(3212, "签名验证不通过", StrUtil.format("请求头sign={}和计算出的sign={}不一致", sign, signSer));
        }

        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    private String getSign(String value, HttpServletRequest headerMap) {
        String nonce = headerMap.getHeader("nonce");
        String timestamp = headerMap.getHeader("timestamp");
        String canonicalRequest = StrUtil.format("{}|{}|{}", StrUtil.blankToDefault(value, ""), nonce, timestamp);
        if (StrUtil.isBlank(playBackSignSecret)) {
            throw new SystemBaseException(3212, "签名验证不通过", "未配置i-boot.safe.play_back_sign_secret");
        }
        return hmacSha256Hex(canonicalRequest, playBackSignSecret);
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (Exception ex) {
            log.error("计算HmacSHA256签名失败", ex);
            throw new SystemBaseException(3212, "签名验证不通过", "签名计算失败");
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }

    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    public Map<String, String[]> getParams(HttpServletRequest request) {
        final Map<String, String[]> map = request.getParameterMap();
        return Collections.unmodifiableMap(map);
    }
}
