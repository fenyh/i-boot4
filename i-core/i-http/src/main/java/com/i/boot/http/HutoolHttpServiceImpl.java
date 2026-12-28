package com.i.boot.http;

import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.i.boot.utils.json.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

/**
 * @author : hui
 * date : 2026/2/10 09:31
 * description : Hutool HTTP 客户端实现
 */
@Slf4j
@Service("hutoolHttpService")
@ConditionalOnProperty(name = "i.http.client", havingValue = "hutool", matchIfMissing = false)
public class HutoolHttpServiceImpl implements HttpService {

    @Override
    public String get(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return HttpUtil.get(url, params);
    }

    @Override
    public <T> T getForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return JsonUtil.string2Obj(HttpUtil.get(url, params), clazz);
    }

    @Override
    public String post(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        return HttpUtil.post(url, params);
    }

    @Override
    public <T> T postForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        return JsonUtil.string2Obj(HttpUtil.post(url, params), clazz);
    }

    @Override
    public String put(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        try (HttpResponse execute = HttpRequest.put(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T putForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        try (HttpResponse execute = HttpRequest.put(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String delete(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        try (HttpResponse execute = HttpRequest.delete(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T deleteForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");

        try (HttpResponse execute = HttpRequest.delete(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String patch(String url, Map<String, Object> params) throws Exception {
        validateUrl(url);
        try (HttpResponse execute = HttpRequest.patch(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T patchForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        try (HttpResponse execute = HttpRequest.patch(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params))
                .timeout(5000)
                .execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    // ==================== 增强请求方法实现 ====================

    @Override
    public String get(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.get(url).form(params);
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T getForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.get(url).form(params);
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String post(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.post(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T postForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.post(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String put(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.put(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T putForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.put(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String delete(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.delete(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T deleteForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.delete(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String patch(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.patch(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T patchForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.patch(url).header("Content-Type", ContentType.JSON.toString())
                .body(JsonUtil.obj2String(params));
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
    }

    @Override
    public String postJson(String url, String json, Map<String, String> headers, Duration timeout) throws Exception {
        validateUrl(url);
        HttpRequest request = HttpRequest.post(url).header("Content-Type", ContentType.JSON.toString())
                .body(json);
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return execute.body();
        }
    }

    @Override
    public <T> T postJsonForObject(String url, String json, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception {
        validateUrl(url);
        validateType(clazz, "clazz");
        HttpRequest request = HttpRequest.post(url).header("Content-Type", ContentType.JSON.toString())
                .body(json);
        if (headers != null) {
            headers.forEach(request::header);
        }
        applyTimeout(request, timeout);
        try (HttpResponse execute = request.execute()) {
            return JsonUtil.string2Obj(execute.body(), clazz);
        }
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

    private void applyTimeout(HttpRequest request, Duration timeout) {
        if (timeout != null) {
            request.timeout((int) timeout.toMillis());
        }
    }
}
