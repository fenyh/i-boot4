package {{package}};

import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import com.i.boot.cache.Cache;
import com.i.boot.utils.password.PasswordUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.*;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "IBOOT_VERIFY_LOCAL", matches = "true")
class ProductFlowTest {
    @LocalServerPort int port;
    @Autowired Cache cache;
    @Autowired JdbcTemplate jdbc;
    @Autowired JsonMapper json;
    HttpClient client;

    @Test
    void loginMenuCrudAndPermissions() throws Exception {
        String name = "test" + UUID.randomUUID().toString().substring(0, 12);
        long user = -System.currentTimeMillis();
        String password = UUID.randomUUID().toString();
        login("iboot", System.getenv("IBOOT_ADMIN_PASSWORD"));
        assertTrue(get("/sys/admin/menu/list/user").toString().contains("biz:product:add"));
        try {
            String manual = uploadManual(name);
            for (int i = 0; i < 2; i++) {
                post("/biz/product/add", Map.of("productName", name + i, "price", 7 + i, "manualUrl", manual, "featured", String.valueOf(i), "available", false,
                        "productionDate", "2024-02-29", "listedAt", "2026-12-31 16:05:02"));
            }
            String query = "/biz/product/page?keyword=" + name + "&pageSize=1&pageIndex=";
            JsonNode filtered = get(query + "1&featured=0");
            assertEquals(1, filtered.path("size").asInt());
            assertEquals(name + "0", filtered.path("list").get(0).path("productName").asString());
            JsonNode range = get(query + "1&priceStart=7&priceEnd=7&productionDateStart=2024-02-29"
                    + "&listedAtEnd=2026-12-31%2016:05:02");
            assertEquals(1, range.path("size").asInt());
            assertEquals(manual, range.path("list").get(0).path("manualUrl").asString());
            assertEquals(0, get(query + "1&productionDateEnd=2024-02-28").path("size").asInt());
            assertEquals(0, get(query + "1&listedAtStart=2026-12-31%2016:05:03").path("size").asInt());
            JsonNode first = get(query + 1);
            assertEquals(2, first.path("size").asInt());
            String id = first.path("list").get(0).path("id").asString();
            assertNotEquals(id, get(query + 2).path("list").get(0).path("id").asString());
            JsonNode added = first.path("list").get(0);
            assertEquals("false", added.path("available").toString());
            assertEquals("2024-02-29", added.path("productionDate").asString());
            assertEquals("2026-12-31 16:05:02", added.path("listedAt").asString());
            post("/biz/product/update", Map.of("id", id, "productName", name, "price", 9, "available", true));
            JsonNode updated = get(query + 1).path("list").get(0);
            assertEquals(9, updated.path("price").asInt());
            assertTrue(updated.path("available").asBoolean());
            assertFalse(updated.hasNonNull("manualUrl"));
            assertFalse(updated.hasNonNull("featured"));
            assertFalse(updated.hasNonNull("productionDate"));
            assertFalse(updated.hasNonNull("listedAt"));
            post("/biz/product/del", Map.of("id", id));
            assertEquals(1, get(query + 1).path("size").asInt());

            jdbc.update("""
                    INSERT INTO sys_user (id, user_name, create_time, update_time, user_nick_name,
                        department_id, department_name, phone_num, dic_status, psd)
                    SELECT ?, ?, now(), now(), ?, department_id, department_name, phone_num, '1', ?
                    FROM sys_user WHERE id = 1
                    """, user, name, name, PasswordUtils.passwordHash(PasswordUtils.getPassword(user, password)));
            jdbc.update("INSERT INTO sys_user_role (id, user_id, role_id) VALUES (?, ?, ?)", user, user, user);
            jdbc.update("INSERT INTO sys_role_menu (id, role_id, menu_id) SELECT ?, ?, id FROM sys_menu WHERE permission_mark = 'biz:product:page'", user, user);
            HttpClient admin = client;
            assertEquals(3102, loginResult(name, "incorrect").path("code").asInt());
            login(name, password);
            assertNull(cache.getString("admin_password_error_count:" + name));
            JsonNode options = get("/sys/admin/dic/type/one?dicTypeCode=sys_yes_no").path("dicDataList");
            assertTrue(options.size() >= 2);
            assertEquals(1, get(query + 1).path("size").asInt());
            String visibleId = get(query + 1).path("list").get(0).path("id").asString();
            assertEquals(3104, request("/biz/product/del", Map.of("id", visibleId)).path("code").asInt());
            assertEquals(3104, request("/biz/product/update", Map.of("id", visibleId, "productName", name,
                    "price", 9, "available", true)).path("code").asInt());
            assertEquals(3104, request("/biz/product/add", Map.of("productName", name, "price", 9, "available", true)).path("code").asInt());
            assertEquals(3104, request("/sys/admin/job/start", Map.of("jobName", "databaseHealthJob")).path("code").asInt());
            assertEquals(3104, request("/sys/admin/job/page", null).path("code").asInt());
            String job = "/sys/admin/job/";
            var settings = Map.of("jobName", "databaseHealthJob", "jobCron", "* * * * * *");
            assertEquals(3104, request(job + "preview", settings).path("code").asInt());
            assertEquals(3104, request(job + "configure", settings).path("code").asInt());
            assertEquals(3104, request(job + "change/status", Map.of("jobName", "databaseHealthJob", "dicStatus", "1")).path("code").asInt());
            assertEquals(3104, request(job + "record/page", null).path("code").asInt());
            jdbc.update("DELETE FROM sys_role_menu WHERE role_id = ?", user);
            assertEquals(3104, request(query + 1, null).path("code").asInt());

            HttpClient original = client;
            client = admin;
            String replacement = "X!8m" + name.substring(4).replace("-", "z");
            String publicKey = get("/sys/core/rsa/get").path("rsaPublicKey").asString();
            String encrypted = new RSA((String) null, publicKey).encryptBase64(replacement, KeyType.PublicKey);
            assertNotEquals(200, request("/sys/admin/user/reset", Map.of("id", 1, "psd", encrypted)).path("code").asInt());
            post("/sys/admin/user/reset", Map.of("id", user, "psd", encrypted));
            client = original;
            assertEquals(3103, request(query + 1, null).path("code").asInt());
            login(name, replacement);
            HttpClient changed = client;
            client = admin;
            post("/sys/admin/user/changeStatus", Map.of("id", user, "dicStatus", "0"));
            client = changed;
            assertEquals(3103, request(query + 1, null).path("code").asInt());
            assertNotEquals(200, loginResult(name, replacement).path("code").asInt());
        } finally {
            jdbc.update("DELETE FROM sys_role_menu WHERE role_id = ?", user);
            jdbc.update("DELETE FROM sys_user_role WHERE user_id = ?", user);
            jdbc.update("DELETE FROM sys_user WHERE id = ?", user);
            jdbc.update("DELETE FROM sys_file_detail WHERE original_filename = ?", name + ".txt");
            jdbc.update("DELETE FROM biz_product WHERE product_name IN (?, ?, ?)", name, name + 0, name + 1);
        }
    }

    private String uploadManual(String name) throws Exception {
        String base = "http://127.0.0.1:" + port;
        String body = "--iboot\r\nContent-Disposition: form-data; name=\"file\"; filename=\"" + name + ".txt\"\r\n"
                + "Content-Type: text/plain\r\n\r\n" + name + "\r\n--iboot--\r\n";
        var upload = HttpRequest.newBuilder(URI.create(base + "/apis/sys/admin/file/upload"))
                .header("Content-Type", "multipart/form-data; boundary=iboot")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var result = json.readTree(client.send(upload, HttpResponse.BodyHandlers.ofString()).body());
        assertEquals(200, result.path("code").asInt(), result.toString());
        String url = result.path("data").path("url").asString();
        assertTrue(url.startsWith("/apis/file/"));
        var download = HttpRequest.newBuilder(URI.create(base + url)).build();
        assertEquals(name, client.send(download, HttpResponse.BodyHandlers.ofString()).body());
        return url;
    }

    void login(String user, String password) throws Exception {
        client = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
        JsonNode result = loginResult(user, password);
        assertEquals(200, result.path("code").asInt(), result.path("msg").asString());
    }

    JsonNode loginResult(String user, String password) throws Exception {
        String key = get("/sys/admin/captcha/get2").path("captchaKey").asString();
        String publicKey = get("/sys/core/rsa/get").path("rsaPublicKey").asString();
        String encrypted = new RSA((String) null, publicKey).encryptBase64(password, KeyType.PublicKey);
        return request("/sys/admin/user/login", Map.of("userName", user, "psd", encrypted,
                "captchaKey", key, "captcha", cache.getString("captcha:" + key)));
    }

    JsonNode get(String path) throws Exception {
        return post(path, null);
    }

    JsonNode post(String path, Object body) throws Exception {
        JsonNode response = request(path, body);
        assertEquals(200, response.path("code").asInt(), path + ": " + response.path("msg"));
        return response.path("data");
    }

    JsonNode request(String path, Object body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/apis" + path));
        if (body != null) {
            builder.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        }
        var response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), path);
        return json.readTree(response.body());
    }
}
