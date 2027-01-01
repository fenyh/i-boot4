package com.acme.probe;

import com.i.boot.api.starter.service.SysRateLimitRuleRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RestController
class RateLimitProbe {
    @Operation(summary = "限流验证")
    @GetMapping("/sample")
    public int sample() {
        return 123;
    }
}

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RateLimitFlowTest {

    @Autowired JdbcTemplate jdbc;
    @Autowired SysRateLimitRuleRefreshService loader;
    @Autowired JsonMapper json;
    @LocalServerPort int port;

    @Test
    void refreshEndpointsAreNotExposed(@Autowired RequestMappingHandlerMapping requestMappingHandlerMapping) {
        var paths = requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
                .flatMap(mapping -> mapping.getPatternValues().stream()).toList();
        assertTrue(paths.contains("/sample"));
        assertFalse(paths.contains("/app/base/limit/refresh"));
        assertFalse(paths.contains("/app/base/hot/refresh"));
    }

    @Test
    void enforceAndRemoveRateLimit() throws Exception {
        String path = "/apis/sample";
        jdbc.update("""
                INSERT INTO sys_rate_limit_rule (id, create_time, update_time, api_uri, limit_for_period,
                    limit_refresh_period, dic_status, dic_limit) VALUES (-1, now(), now(), ?, 1, 60, '1', '2')
                """, path);
        try (HttpClient client = HttpClient.newHttpClient()) {
            var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).build();
            loader.refresh();
            assertEquals(200, code(client, request));
            assertEquals(5003, code(client, request));
            jdbc.update("DELETE FROM sys_rate_limit_rule WHERE id = -1");
            loader.refresh();
            assertEquals(200, code(client, request));
        }
    }

    private int code(HttpClient client, HttpRequest request) throws Exception {
        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        return json.readTree(body).path("code").asInt();
    }
}
