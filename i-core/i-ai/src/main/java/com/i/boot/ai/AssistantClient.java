package com.i.boot.ai;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AssistantClient implements AutoCloseable {
    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final String baseUrl;
    private final String model;

    public AssistantClient(String baseUrl, String model) {
        this.baseUrl = baseUrl.replaceFirst("/+$", "");
        this.model = model;
    }

    @Override
    public void close() {
        http.close();
    }

    public <T> T plan(String key, String instructions, String question, Class<T> type) throws IOException {
        var result = post(key, "/chat/completions", Map.of(
                "model", model, "response_format", Map.of("type", "json_object"),
                "messages", List.of(Map.of("role", "system", "content", instructions),
                        Map.of("role", "user", "content", question))));
        return JSON.readValue(result.at("/choices/0/message/content").asString(""), type);
    }

    public record SearchResult(String text, List<String> sources) {}

    public SearchResult search(String key, String question) throws IOException {
        var result = post(key, "/responses", Map.of(
                "model", model, "store", false, "tools", List.of(Map.of("type", "web_search")),
                "tool_choice", "required", "input", question,
                "instructions", "仅依据本次网页搜索结果回答，标注来源。资料不足时明确说明，不推断后台数据。"));
        boolean searched = false;
        var answer = new StringBuilder();
        var sources = new ArrayList<String>();
        for (var item : result.path("output")) {
            if ("web_search_call".equals(item.path("type").asString())
                    && "completed".equals(item.path("status").asString())) {
                searched = true;
            }
            if (!"message".equals(item.path("type").asString())) continue;
            for (var part : item.path("content")) {
                answer.append(part.path("text").asString(""));
                for (var citation : part.path("annotations")) {
                    String url = citation.path("url").asString("");
                    if ("url_citation".equals(citation.path("type").asString()) && url.startsWith("https://")) {
                        sources.add(url);
                    }
                }
            }
        }
        if (!searched || sources.isEmpty() || answer.toString().isBlank()) {
            return new SearchResult("没有查到可引用的互联网资料。", List.of());
        }
        return new SearchResult(answer.toString(), sources.stream().distinct().toList());
    }

    private JsonNode post(String key, String path, Map<String, Object> body) throws IOException {
        var request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + key)
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))).build();
        try {
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("模型请求失败：" + response.statusCode());
            }
            return JSON.readTree(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        }
    }
}
