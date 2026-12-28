package com.i.boot.http;

import java.util.Map;
import java.time.Duration;

/**
 * HTTP 服务接口
 *
 * @author : hui
 * date : 2026/2/10 09:28
 * description : 提供统一的 HTTP 客户端抽象
 */
public interface HttpService {

    // ==================== 基础请求方法 ====================

    /**
     * GET 请求（返回字符串）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String get(String url, Map<String, Object> params) throws Exception;

    /**
     * GET 请求（返回指定类型对象）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @param clazz  返回类型
     * @param <T>    泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T getForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception;

    /**
     * POST 请求（返回字符串）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String post(String url, Map<String, Object> params) throws Exception;

    /**
     * POST 请求（返回指定类型对象）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @param clazz  返回类型
     * @param <T>    泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T postForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception;

    /**
     * PUT 请求（返回字符串）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String put(String url, Map<String, Object> params) throws Exception;

    /**
     * PUT 请求（返回指定类型对象）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @param clazz  返回类型
     * @param <T>    泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T putForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception;

    /**
     * DELETE 请求（返回字符串）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String delete(String url, Map<String, Object> params) throws Exception;

    /**
     * DELETE 请求（返回指定类型对象）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @param clazz  返回类型
     * @param <T>    泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T deleteForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception;

    /**
     * PATCH 请求（返回字符串）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String patch(String url, Map<String, Object> params) throws Exception;

    /**
     * PATCH 请求（返回指定类型对象）
     *
     * @param url    请求 URL
     * @param params 请求参数
     * @param clazz  返回类型
     * @param <T>    泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T patchForObject(String url, Map<String, Object> params, Class<T> clazz) throws Exception;

    // ==================== 增强请求方法 ====================

    /**
     * GET 请求（带请求头和超时设置）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String get(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * GET 请求（带请求头和超时设置，返回指定类型对象）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T getForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;

    /**
     * POST 请求（带请求头和超时设置）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String post(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * POST 请求（带请求头和超时设置，返回指定类型对象）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T postForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;

    /**
     * PUT 请求（带请求头和超时设置）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String put(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * PUT 请求（带请求头和超时设置，返回指定类型对象）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T putForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;

    /**
     * DELETE 请求（带请求头和超时设置）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String delete(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * DELETE 请求（带请求头和超时设置，返回指定类型对象）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T deleteForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;

    /**
     * PATCH 请求（带请求头和超时设置）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String patch(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * PATCH 请求（带请求头和超时设置，返回指定类型对象）
     *
     * @param url     请求 URL
     * @param params  请求参数
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T patchForObject(String url, Map<String, Object> params, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;

    /**
     * 发送 JSON 格式的 POST 请求
     *
     * @param url     请求 URL
     * @param json    JSON 请求体
     * @param headers 请求头
     * @param timeout 超时时间
     * @return 响应字符串
     * @throws Exception 请求异常
     */
    String postJson(String url, String json, Map<String, String> headers, Duration timeout) throws Exception;

    /**
     * 发送 JSON 格式的 POST 请求（返回指定类型对象）
     *
     * @param url     请求 URL
     * @param json    JSON 请求体
     * @param headers 请求头
     * @param timeout 超时时间
     * @param clazz   返回类型
     * @param <T>     泛型类型
     * @return 响应对象
     * @throws Exception 请求异常
     */
    <T> T postJsonForObject(String url, String json, Map<String, String> headers, Duration timeout, Class<T> clazz) throws Exception;
}
