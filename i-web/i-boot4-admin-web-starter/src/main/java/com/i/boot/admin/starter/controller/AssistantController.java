package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.i.boot.ai.AssistantClient;
import com.i.boot.admin.starter.configuration.AdminMenuPolicy;
import com.i.boot.admin.starter.dto.SysMenuOutDto;
import com.i.boot.admin.starter.dto.SysMenuPageDto;
import com.i.boot.admin.starter.service.SysMenuService;
import jakarta.annotation.PreDestroy;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/sys/admin/ai")
public class AssistantController {
    private static final String RULES = """
            你只把最后一个问题转为后台只读查询 JSON。前文仅用于追问，独立问题重置条件。不得生成答案或 SQL。
            只允许目录中列出的源和字段。不能完整表达问题、缺数据源、意图不清、写操作或要求联网时返回 {}。不得猜测业务值。
            示例：按部门统计失败登录数及涉及账号数，至少两次，按次数降序，前十名：
            {"from":[{"path":"/sys/admin/login/log/page"},{"path":"/sys/admin/user/page","left":"a.loginUserName","right":"userName"}],
             "where":[["a.loginStatus","eq","失败"]],"group":["b.departmentName"],
             "metrics":[["count","*"],["distinct","a.loginUserName"]],"having":[["m0","ge","2"]],"order":["m0","desc"],"limit":10}
            from按顺序命名a,b,c...。首源只写path，后续源用left(已有别名.字段)和right(新源无前缀字段)
            等值内连接，可加outer:true左连接。关联字段类型要一致。主从表按主键和外键关联，登录日志按账号关联用户。
            path只是数据源标识。所有条件都用where，日期范围用起始日ge和结束次日lt。
            where是AND条件数组，每项[别名.字段,运算符,字符串]，支持eq ne gt ge lt le contains starts null notNull。
            字段可加:day :month :year截取日期，如a.createTime:day。日期用yyyy-MM-dd。dicStatus 1启用0停用。
            名称、账号和其他文本条件逐字取自问题原文，不改写或猜测内部编码；状态和日期按上述规则转换。时间使用yyyy-MM-dd HH:mm:ss。
            明细用select指定字段字符串数组；统计用group字段数组和metrics数组，不写select。
            指标按顺序命名m0,m1...，格式[函数,字段]，支持count(*或非空字段)、distinct(去重计数)、sum、avg、min、max。
            条件指标追加三项条件如["count","*","a.loginStatus","eq","失败"]，占比用["percent","*","a.loginStatus","eq","失败"]。
            having用于聚合后过滤；order为[字段或指标代号,asc或desc]，limit仅用于前N，page为展示页码，每页10条。
            除from外均可省略。今天是 %s。以下是已授权目录，fields为返回字段及说明，后缀为类型和说明：%s
            """;
    private final AssistantClient client;
    private final ObjectProvider<RequestMappingHandlerMapping> mapping;

    private final SysMenuController menus;
    private final SysMenuService menuService;
    private final AdminMenuPolicy menuPolicy;
    private final ObjectProvider<SysOnlineUserManagerController> online;
    private final NamedParameterJdbcTemplate jdbc;

    public AssistantController(@Value("${i.ai.base-url:https://api.openai.com/v1}") String baseUrl,
                               @Value("${i.ai.model:gpt-4.1-mini}") String model,
                               @Qualifier("requestMappingHandlerMapping") ObjectProvider<RequestMappingHandlerMapping> mapping,
                               NamedParameterJdbcTemplate jdbc, SysMenuController menus,
                               SysMenuService menuService, AdminMenuPolicy menuPolicy,
                               ObjectProvider<SysOnlineUserManagerController> online) {
        this.menus = menus;
        this.menuService = menuService;
        this.menuPolicy = menuPolicy;
        this.online = online;
        this.jdbc = jdbc;
        this.client = new AssistantClient(baseUrl, model);
        this.mapping = mapping;
    }

    @PreDestroy
    void close() {
        client.close();
    }

    public record Question(@NotBlank @Size(max = 500) String question,
                           @Size(max = 3) List<@NotBlank @Size(max = 500) String> history, boolean web) {}

    record Input(String path, String left, String right, Boolean outer) {}
    record Plan(List<Input> from, List<List<String>> where, List<String> select, List<String> group,
                List<List<String>> metrics, List<List<String>> having, List<String> order, Integer limit, Integer page) {}

    public record Answer(String text, List<String> rows, List<String> sources) {
        Answer(String text) {
            this(text, List.of(), List.of());
        }
    }

    // 不使用记录请求参数的 @Operation 切面。
    @PostMapping("/ask")
    @SaCheckLogin
    public Answer ask(@RequestHeader("X-AI-Key") String key, @Valid @RequestBody Question input) {
        if (key.isBlank()) return new Answer("请填写 API Key。");
        try {
            if (input.web()) {
                var result = client.search(key, input.question());
                return new Answer(result.text(), List.of(), result.sources());
            }
            var permissions = new HashSet<>(StpUtil.getPermissionList());
            var catalog = AssistantCatalog.discover(mapping.getObject().getHandlerMethods(),
                    mark -> permissions.contains(mark) || permissions.contains("*") || permissions.contains("*:*:*"), StpUtil::hasRole);
            var scope = new AssistantScope(StpUtil.getLoginIdAsLong(), () -> online.getObject().onlineUsers(),
                    () -> menus.listUserMenu().stream().map(SysMenuOutDto::getId).toList(),
                    admin -> menuPolicy.available(menuService.listMenu(new SysMenuPageDto()), admin)
                            .stream().map(SysMenuOutDto::getId).toList());
            return plan(key, input, catalog, scope);
        } catch (IOException | JacksonException | IllegalArgumentException e) {
            return new Answer("模型调用或解析失败，请检查 Key 和模型配置。本次没有可用结果。");
        }
    }

    Answer plan(String key, Question input, Map<String, AssistantCatalog.Source> catalog, AssistantScope scope) throws IOException {
        String context = input.history() == null ? "" : String.join("\n", input.history());
        String prompt = "前文：" + context + "\n当前问题：" + input.question();
        var descriptions = new TreeMap<String, String>();
        catalog.forEach((path, source) -> descriptions.put(path, source.description()));
        String instructions = RULES.formatted(LocalDate.now(ZoneId.of("Asia/Shanghai")),
                JsonMapper.builder().build().writeValueAsString(descriptions));
        var plan = client.plan(key, instructions, prompt, Plan.class);
        try {
            return new AssistantQuery(catalog, scope, context + "\n" + input.question()).execute(plan, jdbc);
        } catch (IllegalArgumentException | java.time.DateTimeException e) {
            return new Answer("无法确认数据源、查看权限或查询条件，请检查查询范围。");
        } catch (DataAccessException e) {
            return new Answer("数据库未能完成本次查询，无法确认结果。");
        }
    }
}
