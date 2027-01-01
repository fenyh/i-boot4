package com.acme.acceptance.business.product;

import com.i.boot.utils.password.PasswordUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "IBOOT_VERIFY_LOCAL", matches = "true")
@TestPropertySource(properties = {"i-boot.admin.rate-limit.enabled=true", "i-boot.admin.sentinel.enabled=true"})
class RuleFlowTest extends ProductFlowTest {
    @Override
    void loginMenuCrudAndPermissions() {}

    @Test
    void rulesAndDelegation() throws Exception {
        login("iboot", System.getenv("IBOOT_ADMIN_PASSWORD"));
        String menus = get("/sys/admin/menu/list/user").toString();
        assertTrue(menus.contains("sys:rate:limit:page"));
        assertTrue(menus.contains("sys:sentinel:page"));
        assertFalse(menus.contains("sys:rate:limit:refresh"));
        assertFalse(menus.contains("sys:sentinel:refresh"));
        String rate = "/sys/admin/rate/limit/rule/";
        String sentinel = "/sys/admin/sentinel/rule/";
        String uri = "/apis/verify-" + System.currentTimeMillis();
        long id = -System.currentTimeMillis();
        String name = "rule" + (-id);
        String password = UUID.randomUUID().toString();
        try {
            assertNotEquals(200, request(rate + "add", Map.of("apiUri", uri, "count", 5, "durationInSec", 1,
                    "dicStatus", "1")).path("code").asInt());
            post(rate + "add", Map.of("apiUri", uri, "limitForPeriod", 5, "limitRefreshPeriod", 2,
                    "dicStatus", "1", "dicLimit", "1"));
            var rule = get(rate + "page?apiUri=" + uri).path("list").get(0);
            assertEquals(5, rule.path("limitForPeriod").asInt());
            assertEquals(2, rule.path("limitRefreshPeriod").asInt());
            post(rate + "update", Map.of("id", rule.path("id").asString(), "apiUri", uri,
                    "limitForPeriod", 8, "limitRefreshPeriod", 3, "dicStatus", "1", "dicLimit", "2"));
            assertEquals(8, get(rate + "page?apiUri=" + uri).path("list").get(0).path("limitForPeriod").asInt());
            post(sentinel + "add", Map.of("apiUri", uri, "count", 3, "durationInSec", 1, "grade", 1,
                    "dicStatus", "1", "dicType", "HOT", "useLoginToken", 1));
            assertEquals("HOT", get(sentinel + "page?apiUri=" + uri).path("list").get(0).path("dicType").asString());

            jdbc.update("INSERT INTO sys_role (id, role_name, dic_status, create_time, update_time) VALUES (?, ?, '1', now(), now())", id, name);
            jdbc.update("""
                    INSERT INTO sys_user (id, user_name, create_time, update_time, user_nick_name,
                        department_id, department_name, phone_num, dic_status, psd)
                    SELECT ?, ?, now(), now(), ?, department_id, department_name, phone_num, '1', ?
                    FROM sys_user WHERE id = 1
                    """, id, name, name, PasswordUtils.passwordHash(PasswordUtils.getPassword(id, password)));
            jdbc.update("INSERT INTO sys_user_role (id, user_id, role_id) VALUES (?, ?, ?)", id, id, id);
            String role = "/sys/admin/role/menu/";
            String available = get(role + "get?id=" + id).path("menuList").toString();
            assertFalse(available.contains("sys:menu:list"));
            assertTrue(available.contains("sys:rate:limit:page"));
            String select = "SELECT id::text FROM sys_menu WHERE permission_mark = ?";
            String restricted = jdbc.queryForObject(select, String.class, "sys:menu:list");
            assertNotEquals(200, request(role + "add", Map.of("roleId", id, "menuIds", List.of(restricted))).path("code").asInt());
            var grants = jdbc.queryForList("SELECT id::text FROM sys_menu WHERE permission_mark IN ('sys:rate:limit:page','sys:param:page','sys:dic:type:page')", String.class);
            post(role + "add", Map.of("roleId", id, "menuIds", grants));
            login(name, password);
            assertTrue(get("/sys/admin/menu/list/user").toString().contains("sys:rate:limit:page"));
            get(rate + "page");
            get("/sys/admin/param/page");
            get("/sys/admin/dic/type/page");
            assertEquals(3104, request("/sys/admin/menu/list", null).path("code").asInt());
            assertEquals(3104, request(sentinel + "page", null).path("code").asInt());
            assertEquals(3104, request(rate + "del", Map.of("id", rule.path("id").asString())).path("code").asInt());
        } finally {
            jdbc.update("DELETE FROM sys_role_menu WHERE role_id=?", id);
            jdbc.update("DELETE FROM sys_user_role WHERE user_id=?", id);
            jdbc.update("DELETE FROM sys_user WHERE id=?", id);
            jdbc.update("DELETE FROM sys_role WHERE id=?", id);
            jdbc.update("DELETE FROM sys_rate_limit_rule WHERE api_uri=?", uri);
            jdbc.update("DELETE FROM sys_sentinel_rule WHERE api_uri=?", uri);
        }
    }
}
