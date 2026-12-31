package com.acme.acceptance.business.product;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "IBOOT_VERIFY_LOCAL", matches = "true")
class RelationFlowTest extends ProductFlowTest {
    @Override
    void loginMenuCrudAndPermissions() {}

    @Test
    void aggregateTreeAndRollback() throws Exception {
        login("iboot", System.getenv("IBOOT_ADMIN_PASSWORD"));
        jdbc.update("INSERT INTO biz_group VALUES (42, 'group A')");
        assertEquals("group A", get("/biz/customer/choices").get(0).path("label").asString());
        var line = Map.of("itemName", "book", "quantity", 3);
        String root = post("/biz/customer/add", Map.of("customerName", "root", "groupId", 42,
                "details", List.of(line))).asString();
        String child = post("/biz/customer/add", Map.of("customerName", "child", "parentId", root,
                "details", List.of())).asString();
        assertEquals(2, get("/biz/customer/parents").size());
        assertEquals(1, get("/biz/customer/page?groupId=42").path("size").asInt());
        var items = get("/biz/customer/details?id=" + root);
        assertEquals(1, items.size());
        String id = items.get(0).path("id").asString();
        var changed = Map.of("id", id, "itemName", "book", "quantity", 4);
        reject("update", Map.of("id", child, "customerName", "wrong", "details", List.of(changed)));
        reject("update", Map.of("id", root, "parentId", child, "customerName", "cycle", "details", List.of()));
        reject("del", Map.of("id", root));
        reject("update", Map.of("id", root, "customerName", "wrong", "details",
                List.of(changed, Map.of("itemName", "invalid", "quantity", -1))));
        assertEquals(0, get("/biz/customer/page?keyword=wrong").path("size").asInt());
        assertEquals(3, get("/biz/customer/details?id=" + root).get(0).path("quantity").asInt());
        post("/biz/customer/update", Map.of("id", root, "customerName", "root", "details", List.of(changed)));
        var updated = get("/biz/customer/details?id=" + root).get(0);
        assertEquals(id, updated.path("id").asString());
        assertEquals(4, updated.path("quantity").asInt());
        post("/biz/customer/del", Map.of("id", child));
        post("/biz/customer/del", Map.of("id", root));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM biz_item", Integer.class));
    }

    private void reject(String action, Object body) throws Exception {
        assertNotEquals(200, request("/biz/customer/" + action, body).path("code").asInt());
    }
}
