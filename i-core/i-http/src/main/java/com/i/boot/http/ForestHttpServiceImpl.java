package com.i.boot.http;

import com.dtflys.forest.Forest;
import com.dtflys.forest.http.ForestRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

/**
 * @author : hui
 * date : 2026/2/10 09:31
 * description : Forest HTTP 客户端实现
 */
@Slf4j
@Service("forestHttpService")
@ConditionalOnProperty(name = "i.http.client", havingValue = "forest", matchIfMissing = true)
public class ForestHttpServiceImpl implements HttpService {

    @Override
    public String get(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return Forest.get(url).addQuery(params).executeAsString();
    }

    @Override
    public <T> T getForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return Forest.get(url).addQuery(params).execute(clazz);
    }

    @Override
    public String post(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return Forest.post(url).addBody(params).executeAsString();
    }

    @Override
    public <T> T postForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return Forest.post(url).addBody(params).execute(clazz);
    }

    @Override
    public String put(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return Forest.put(url).addBody(params).executeAsString();
    }

    @Override
    public <T> T putForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return Forest.put(url).addBody(params).execute(clazz);
    }

    @Override
    public String delete(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return Forest.delete(url).addQuery(params).executeAsString();
    }

    @Override
    public <T> T deleteForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return Forest.delete(url).addQuery(params).execute(clazz);
    }

    @Override
    public String patch(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return Forest.patch(url).addBody(params).executeAsString();
    }

    @Override
    public <T> T patchForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return Forest.patch(url).addBody(params).execute(clazz);
    }

    // ==================== 增强请求方法实现 ====================

    @Override
    public String get(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout)
            throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.get(url).addQuery(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T getForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout,
                              Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.get(url).addQuery(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    @Override
    public String post(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout)
            throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.post(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T postForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout,
                               Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.post(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    @Override
    public String put(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout)
            throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.put(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T putForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout,
                              Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.put(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    @Override
    public String delete(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout)
            throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.delete(url).addQuery(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T deleteForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout,
                                 Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.delete(url).addQuery(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    @Override
    public String patch(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout)
            throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.patch(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T patchForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout,
                                Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.patch(url).addBody(params);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    @Override
    public String postJson(String url, String json, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        ForestRequest<?> request = Forest.post(url).contentTypeJson().addBody(json);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.executeAsString();
    }

    @Override
    public <T> T postJsonForObject(String url, String json, Map<String, String> headers, Duration timeout,
                                   Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        ForestRequest<?> request = Forest.post(url).contentTypeJson().addBody(json);
        if (headers != null) {
            headers.forEach(request::addHeader);
        }
        applyTimeout(request, timeout);
        return request.execute(clazz);
    }

    private void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL must not be null or empty");
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }
    }

    private void validateType(Class<?> type, String paramName) {
        if (type == null) {
            throw new IllegalArgumentException(paramName + " must not be null");
        }
    }

    private void applyTimeout(ForestRequest<?> request, Duration timeout) {
        if (timeout != null) {
            int timeoutMs = (int) timeout.toMillis();
            request.connectTimeout(timeoutMs).readTimeout(timeoutMs);
        }
    }
}
