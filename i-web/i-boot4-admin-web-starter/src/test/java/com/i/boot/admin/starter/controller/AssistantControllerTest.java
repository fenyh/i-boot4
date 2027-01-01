package com.i.boot.admin.starter.controller;

import com.i.boot.admin.starter.controller.AssistantController.Question;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.i.boot.admin.starter.annotation.AssistantTable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mybatisflex.annotation.Table;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import java.math.BigDecimal;
import java.util.UUID;
import com.i.boot.web.core.dto.BasePageDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import com.i.boot.web.core.dto.PageResult;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AssistantControllerTest {
    private static final String PLAN = """
            {"from":[{"path":"/sys/admin/user/page"}],"where":[["a.dicStatus","eq","1"]],"metrics":[["count","*"]]}
            """;
    private final Question question = new Question("列出启用的用户", List.of(), false);
    private HttpServer server;
    private SingleConnectionDataSource db;
    private NamedParameterJdbcTemplate jdbc;
    private final AssistantScope scope = new AssistantScope(2, List::of, List::of, admin -> List.of());
    private AssistantController controller;
    private volatile String body;
    private volatile String path;
    private volatile String reply;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                path = exchange.getRequestURI().getPath();
                body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                byte[] data = reply.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, data.length);
                exchange.getResponseBody().write(data);
            }
        });
        server.start();
        String pg = System.getenv("IB4_TEST_PG_URL");
        db = pg == null ? new SingleConnectionDataSource("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE", true)
                : new SingleConnectionDataSource(pg, "postgres", System.getenv("IB4_TEST_PG_PASSWORD"), true);
        jdbc = new NamedParameterJdbcTemplate(db);
        controller = new AssistantController("http://127.0.0.1:" + server.getAddress().getPort(),
                "test", null, jdbc, null, null, null, null);
        plan(PLAN);
    }

    @AfterEach
    void stop() {
        controller.close();
        server.stop(0);
        db.destroy();
    }

    private void plan(String json) {
        reply = JsonMapper.builder().build().writeValueAsString(
                Map.of("choices", List.of(Map.of("message", Map.of("content", json)))));
    }

    @RequestMapping("/biz/orders")
    static class Orders {
        @GetMapping("/page")
        @SaCheckPermission("biz:orders:page")
        @AssistantTable(value = Order.class, owner = "ownerId")
        public PageResult<Order> page(BasePageDto query) {
            throw new AssertionError("发现目录时不应调用业务接口");
        }
    }

    static class Routes extends RequestMappingHandlerMapping {
        final Map<RequestMappingInfo, HandlerMethod> routes = new java.util.HashMap<>();

        void scan(Object controller) {
            for (var method : controller.getClass().getDeclaredMethods()) {
                var info = getMappingForMethod(method, controller.getClass());
                if (info != null) routes.put(info, new HandlerMethod(controller, method));
            }
        }
    }

    @Test
    void discoversAuthorizedQueriesWithoutRegisteringModules() throws IOException {
        var routes = new Routes();
        routes.scan(new Orders());
        routes.scan(new SysUserManagerController());
        routes.scan(new SysOnlineUserManagerController());
        routes.scan(new SysMenuController());
        routes.scan(new SysRoleMangerController());
        routes.scan(new SysDicTypeDataController());
        routes.scan(new SysAreaManagerController());
        routes.scan(new SysJobRecordController());
        routes.scan(new SysDepartmentController());
        var restricted = AssistantCatalog.discover(routes.routes, p -> p.equals("sys:role:page") || p.equals("sys:menu:list"), r -> false);
        assertFalse(restricted.containsKey("/sys/admin/role/user/list"));
        assertFalse(restricted.containsKey("/sys/admin/dic/type/list"));
        assertFalse(restricted.containsKey("/sys/admin/area/get"));
        var catalog = AssistantCatalog.discover(routes.routes, mark -> !mark.equals("sys:user:get"), r -> true);
        assertFalse(restricted.containsKey("/sys/admin/menu/list"));
        assertTrue(catalog.get("/sys/admin/role/user/list").fields().containsKey("roleId"));
        assertTrue(catalog.get("/sys/admin/dic/type/list").fields().containsKey("dicTypeCode"));
        assertTrue(catalog.get("/sys/admin/area/get").fields().containsKey("pCode"));
        assertTrue(catalog.get("/sys/admin/job/record/page").fields().containsKey("jobTimeConsuming"));
        assertTrue(catalog.get("/sys/admin/department/page").fields().containsKey("pId"));
        var orderFields = catalog.get("/biz/orders/page").fields();
        assertTrue(orderFields.containsKey("amount"));
        assertFalse(orderFields.containsKey("remark"));
        assertFalse(orderFields.containsKey("apiKey"));
        assertTrue(catalog.get("/sys/admin/user/page").fields().containsKey("id"));
        assertTrue(catalog.get("/sys/admin/online/page").fields().containsKey("userName"));
        assertTrue(catalog.containsKey("/sys/admin/menu/list"));
        assertFalse(catalog.containsKey("/sys/admin/user/get"));
        assertFalse(catalog.containsKey("/sys/admin/user/del"));
        assertFalse(catalog.get("/sys/admin/user/page").fields().containsKey("psd"));
        jdbc.getJdbcTemplate().execute("CREATE TEMPORARY TABLE sys_user (id bigint, dic_status varchar(1))");
        jdbc.getJdbcTemplate().execute("INSERT INTO sys_user VALUES (1,'1'),(2,'0')");
        var result = controller.plan("test-key", question, catalog, scope);
        assertEquals(List.of("计数(全部)：1"), result.rows(), result.text());
        assertEquals("/chat/completions", path);
        assertFalse(body.contains("tools"));
        assertTrue(body.contains("/biz/orders/page"));
        assertFalse(body.contains("/sys/admin/user/get"));
    }

    @Test
    void refusesUnauthorizedSourcesAndModelAnswers() throws IOException {
        var routes = new Routes();
        routes.scan(new SysUserManagerController());
        var catalog = AssistantCatalog.discover(routes.routes, p -> false, r -> false);
        assertTrue(controller.plan("test-key", question, catalog, scope).text().contains("查看权限"));
        plan("{}");
        assertTrue(controller.plan("test-key", question, catalog, scope).rows().isEmpty());
        plan("{\"sql\":\"select 1\"}");
        assertThrows(tools.jackson.core.JacksonException.class, () -> controller.plan("test-key", question, catalog, scope));
    }

    @Test
    void searchNeedsExplicitFlagAndEvidence() {
        var web = new Question("搜索公开资料", List.of("内部问题"), true);
        reply = """
                {"output":[{"type":"message","content":[{"text":"未经核实"}]}]}
                """;
        assertTrue(controller.ask("test-key", web).text().contains("没有查到"));
        assertEquals("/responses", path);
        var payload = JsonMapper.builder().build().readTree(body);
        assertEquals(web.question(), payload.path("input").asString());
        assertFalse(body.contains("内部问题"));
        reply = """
                {"output":[{"type":"web_search_call","status":"completed"},
                {"type":"message","content":[{"text":"资料","annotations":[{"type":"url_citation","url":"https://example.org"}]}]}]}
                """;
        assertEquals(List.of("https://example.org"), controller.ask("test-key", web).sources());
    }
    @Test
    void aggregatesAllRowsWithOwnerScopeAndNoIntermediatePage() {
        var routes = new Routes();
        routes.scan(new Orders());
        routes.scan(new SysUserManagerController());
        var catalog = AssistantCatalog.discover(routes.routes, p -> true, r -> false);
        var sql = jdbc.getJdbcTemplate();
        sql.execute("CREATE TEMPORARY TABLE sys_user (id bigint, department_name varchar(16))");
        sql.execute("INSERT INTO sys_user VALUES (1,'研发'),(2,'销售'),(3,'财务')");
        sql.execute("CREATE TEMPORARY TABLE orders (id bigint, owner_id bigint, customer_id bigint, amount numeric(14,2), state varchar(10), create_time timestamp)");
        String series = System.getenv("IB4_TEST_PG_URL") == null ? "system_range(1, 30002)" : "generate_series(1, 30002)";
        sql.execute("INSERT INTO orders SELECT n, 2, 1, 0.10, CASE WHEN MOD(n,2)=0 THEN '完成' ELSE '待付款' END,"
                + " TIMESTAMP '2026-12-01 08:00:00' FROM " + series + " AS s(n)");
        sql.execute("INSERT INTO orders VALUES (30003,3,1,500,'完成',TIMESTAMP '2026-12-01 08:00:00')");
        var result = query(catalog, """
                {"from":[{"path":"/biz/orders/page"},{"path":"/sys/admin/user/page","left":"a.customerId","right":"id"}],
                "group":["b.departmentName","a.createTime:month"],"metrics":[["count","*"],["sum","a.amount"],
                ["percent","*","a.state","eq","完成"],["distinct","a.customerId"]],"having":[["m0","gt","20000"]],
                "order":["m1","desc"],"limit":1}
                """);
        assertEquals(1, result.rows().size(), result.text());
        String row = result.rows().getFirst();
        for (String value : List.of("研发", "2026-12", "30002", "3000.2", "：50", "去重数(a.customerId)：1")) {
            assertTrue(row.contains(value), row);
        }
        var page = query(catalog, """
                {"from":[{"path":"/biz/orders/page"}],"select":["a.id"],"order":["a.id","asc"],"page":3001}
                """);
        assertEquals(List.of("id：30001", "id：30002"), page.rows());
        var unmatched = query(catalog, """
                {"from":[{"path":"/sys/admin/user/page"},{"path":"/biz/orders/page","left":"a.id","right":"customerId","outer":true}],
                 "where":[["b.id","null",""]],"select":["a.departmentName"]}
                """);
        assertEquals(2, unmatched.rows().size());
        assertTrue(unmatched.rows().getFirst().contains("财务"));
        assertThrows(IllegalArgumentException.class, () -> query(catalog, """
                {"from":[{"path":"/biz/orders/page"}],"order":["a.id; delete from orders","asc"]}
                """));
    }

    @Test
    void restrictsRolesAndBindsFilterValues() {
        var routes = new Routes();
        routes.scan(new SysRoleMangerController());
        var catalog = AssistantCatalog.discover(routes.routes, p -> true, r -> false);
        jdbc.getJdbcTemplate().execute("CREATE TEMPORARY TABLE sys_role (id bigint, mark varchar(12), role_name varchar(30))");
        jdbc.getJdbcTemplate().execute("INSERT INTO sys_role VALUES (1,'admin','管理员'),(2,'common','员工')");
        String roles = """
                {"from":[{"path":"/sys/admin/role/page"}],"select":["a.roleName"]}
                """;
        var admin = new AssistantScope(1, List::of, List::of, all -> List.of());
        var allRoles = query(catalog, roles, admin);
        assertEquals(2, allRoles.rows().size());
        assertTrue(allRoles.rows().stream().anyMatch(row -> row.contains("管理员")));
        var result = query(catalog, roles);
        assertEquals(1, result.rows().size());
        assertTrue(result.rows().getFirst().contains("员工"));
        var none = query(catalog, """
                {"from":[{"path":"/sys/admin/role/page"}],"where":[["a.roleName","eq","' OR 1=1 --"]],"metrics":[["count","*"]]}
                """);
        assertTrue(none.text().contains("未查到"));
    }

    @Test
    void personalMenuOnlyIncludesAssignedIds() {
        var routes = new Routes();
        routes.scan(new SysMenuController());
        var catalog = AssistantCatalog.discover(routes.routes, p -> false, r -> false);
        jdbc.getJdbcTemplate().execute("CREATE TEMPORARY TABLE sys_menu (id bigint, menu_name varchar(30))");
        jdbc.getJdbcTemplate().execute("INSERT INTO sys_menu VALUES (1,'订单'),(2,'系统设置'),(3,'通知')");
        String menus = """
                {"from":[{"path":"/sys/admin/menu/list/user"}],"select":["a.menuName"]}
                """;
        var assigned = new AssistantScope(2, List::of, () -> List.of(1L, 3L), admin -> List.of());
        var rows = query(catalog, menus, assigned).rows();
        assertEquals(2, rows.size());
        assertTrue(rows.stream().noneMatch(row -> row.contains("系统设置")));
        assertTrue(query(catalog, menus).rows().isEmpty());
    }

    private AssistantController.Answer query(Map<String, AssistantCatalog.Source> catalog, String plan) {
        return query(catalog, plan, scope);
    }

    private AssistantController.Answer query(Map<String, AssistantCatalog.Source> catalog, String plan, AssistantScope user) {
        return new AssistantQuery(catalog, user, "统计完成订单，角色名 ' OR 1=1 --").execute(
                JsonMapper.builder().build().readValue(plan, AssistantController.Plan.class), jdbc);
    }
}

@Table("orders")
class Order {
    Long id;
    Long ownerId;
    Long customerId;
    @JsonProperty("remark")
    String secret;
    @JsonProperty("apiKey")
    String externalValue;
    BigDecimal amount;
    String state;
    java.util.Date createTime;
}
