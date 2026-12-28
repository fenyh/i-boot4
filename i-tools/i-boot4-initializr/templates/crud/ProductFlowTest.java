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
    private HttpClient client;

    @Test
    void loginMenuCrudAndPermissions() throws Exception {
        String name = "test" + UUID.randomUUID().toString().substring(0, 12);
        long user = -System.currentTimeMillis();
        String password = UUID.randomUUID().toString();
        login("iboot", System.getenv("IBOOT_ADMIN_PASSWORD"));
        assertTrue(get("/sys/admin/menu/list/user").toString().contains("biz:product:add"));
        String job = "/sys/admin/job/";
        var task = Map.of("jobName", "databaseHealthJob");
        var settings = Map.of("jobName", "databaseHealthJob", "jobCron", "* * * * * *", "jobDesc", "验收");
        int automatic = completed("自动");
        int manual = completed("手动");
        post(job + "configure", settings);
        post(job + "change/status", Map.of("jobName", "databaseHealthJob", "dicStatus", "1"));
        try {
            for (int i = 0; i < 50 && completed("自动") == automatic; i++) Thread.sleep(100);
            assertTrue(completed("自动") > automatic);
        } finally {
            post(job + "change/status", Map.of("jobName", "databaseHealthJob", "dicStatus", "0"));
        }
        post(job + "start", task);
        for (int i = 0; i < 50 && completed("手动") == manual; i++) Thread.sleep(100);
        assertTrue(completed("手动") > manual);
        String filter = "?jobName=databaseHealthJob&pageIndex=1&pageSize=10";
        assertEquals("0", get(job + "page" + filter).path("list").get(0).path("dicStatus").asString());
        assertTrue(get(job + "record/page" + filter).path("size").asInt() >= 2);
        try {
            for (int i = 0; i < 2; i++) {
                post("/biz/product/add", Map.of("productName", name + i, "price", 7));
            }
            String query = "/biz/product/page?keyword=" + name + "&pageSize=1&pageIndex=";
            JsonNode first = get(query + 1);
            assertEquals(2, first.path("size").asInt());
            String id = first.path("list").get(0).path("id").asString();
            assertNotEquals(id, get(query + 2).path("list").get(0).path("id").asString());
            post("/biz/product/update", Map.of("id", id, "productName", name, "price", 8));
            assertEquals(8, get(query + 1).path("list").get(0).path("price").asInt());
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
            login(name, password);
            assertEquals(3104, request(job + "configure", settings).path("code").asInt());
            assertEquals(3104, request(job + "start", task).path("code").asInt());
            assertEquals(3104, request(job + "change/status", Map.of("jobName", "databaseHealthJob", "dicStatus", "1")).path("code").asInt());
            assertEquals(3104, request(job + "record/page" + filter, null).path("code").asInt());
            assertEquals(1, get(query + 1).path("size").asInt());
            assertEquals(3104, request("/biz/product/add", Map.of("productName", name, "price", 9)).path("code").asInt());
            jdbc.update("DELETE FROM sys_role_menu WHERE role_id = ?", user);
            assertEquals(3104, request(query + 1, null).path("code").asInt());
        } finally {
            jdbc.update("DELETE FROM sys_role_menu WHERE role_id = ?", user);
            jdbc.update("DELETE FROM sys_user_role WHERE user_id = ?", user);
            jdbc.update("DELETE FROM sys_user WHERE id = ?", user);
            jdbc.update("DELETE FROM biz_product WHERE product_name IN (?, ?, ?)", name, name + 0, name + 1);
        }
    }

    private int completed(String trigger) {
        return jdbc.queryForObject("SELECT count(*) FROM sys_job_record WHERE job_name='databaseHealthJob' AND remark=? AND job_status='SUCCESS'", Integer.class, trigger);
    }

    private void login(String user, String password) throws Exception {
        client = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
        String key = get("/sys/admin/captcha/get2").path("captchaKey").asString();
        String publicKey = get("/sys/core/rsa/get").path("rsaPublicKey").asString();
        String encrypted = new RSA((String) null, publicKey).encryptBase64(password, KeyType.PublicKey);
        post("/sys/admin/user/login", Map.of("userName", user, "psd", encrypted,
                "captchaKey", key, "captcha", cache.getString("captcha:" + key)));
    }

    private JsonNode get(String path) throws Exception {
        return post(path, null);
    }

    private JsonNode post(String path, Object body) throws Exception {
        JsonNode response = request(path, body);
        assertEquals(200, response.path("code").asInt(), path + ": " + response.path("msg"));
        return response.path("data");
    }

    private JsonNode request(String path, Object body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/apis" + path));
        if (body != null) {
            builder.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)));
        }
        var response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), path);
        return json.readTree(response.body());
    }
}
