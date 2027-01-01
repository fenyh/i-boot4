package com.i.boot.admin.starter.controller;

import com.i.boot.admin.starter.controller.AssistantCatalog.FieldInfo;
import com.i.boot.admin.starter.controller.AssistantCatalog.Source;
import com.i.boot.admin.starter.controller.AssistantController.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

final class AssistantQuery {
    private record Expr(String sql, String label, Class<?> type) {}
    private final Map<String, Source> catalog;
    private final Map<String, Expr> fields = new LinkedHashMap<>();
    private final Map<String, Expr> output = new LinkedHashMap<>();
    private final Map<String, Object> args = new HashMap<>();
    private final List<String> summary = new ArrayList<>();
    private final List<String> stableOrder = new ArrayList<>();
    private final AssistantScope scope;
    private final String question;

    AssistantQuery(Map<String, Source> catalog, AssistantScope scope, String question) {
        this.catalog = catalog;
        this.scope = scope;
        this.question = question;
    }

    Answer execute(Plan plan, NamedParameterJdbcTemplate jdbc) {
        if (plan == null || plan.from() == null || plan.from().isEmpty()) {
            return new Answer("当前可查看的数据不足以回答，或查询条件不明确。请说明要查的模块和条件。");
        }
        require(plan.from().size() <= 26);
        String from = sources(plan.from());
        String where = conditions(plan.where(), false);
        var group = list(plan.group());
        var metrics = list(plan.metrics());
        boolean grouped = !group.isEmpty() || !metrics.isEmpty();
        if (grouped) {
            require(list(plan.select()).isEmpty());
            group.forEach(key -> output.put(key, field(key)));
            for (int i = 0; i < metrics.size(); i++) output.put("m" + i, metric(metrics.get(i)));
        } else {
            require(list(plan.having()).isEmpty());
            if (list(plan.select()).isEmpty()) output.putAll(fields);
            else plan.select().forEach(key -> output.put(key, field(key)));
        }
        var select = new StringJoiner(", ");
        int index = 0;
        for (var expr : output.values()) select.add(expr.sql + " AS c" + index++);
        if (!grouped && !list(plan.order()).isEmpty()) select.add(field(plan.order().getFirst()).sql + " AS sort_key");
        if (!grouped) {
            for (int i = 0; i < stableOrder.size(); i++) select.add(stableOrder.get(i) + " AS k" + i);
        }
        String sql = "SELECT " + select + (grouped ? ", COUNT(*) AS matched" : "") + " FROM " + from + where;
        if (!group.isEmpty()) sql += " GROUP BY " + group.stream().map(k -> field(k).sql).collect(Collectors.joining(", "));
        String filtered = conditions(plan.having(), true);
        String order = ordering(plan, grouped, group.size());
        int page = plan.page() == null ? 1 : plan.page();
        long offset = (page - 1L) * 10;
        long limit = plan.limit() == null ? Long.MAX_VALUE : plan.limit();
        require(page > 0 && limit > 0);
        if (plan.limit() != null) summary.add("前 " + limit + " 项");
        String title = String.join(" · ", summary) + "\n";
        if (offset >= limit) return new Answer(title + "已超出指定的结果范围。");

        // 聚合和分组后筛选均先于结果分页，明细不回传给模型。
        String query = "SELECT q.*, COUNT(*) OVER () AS total_rows FROM (" + sql + ") q" + filtered
                + order + " LIMIT :take OFFSET :skip";
        args.put("take", Math.min(10L, limit - offset));
        args.put("skip", offset);
        var rows = jdbc.queryForList(query, args);
        if (rows.isEmpty()) return new Answer(title + (page > 1 ? "第 " + page + " 页没有记录。" : "未查到匹配记录（0 条）。"));
        long total = ((Number) rows.getFirst().get("total_rows")).longValue();
        if (grouped && group.isEmpty() && ((Number) rows.getFirst().get("matched")).longValue() == 0) {
            return new Answer(title + "未查到匹配记录（0 条）。");
        }
        var lines = new ArrayList<String>();
        for (var row : rows) {
            var line = new StringJoiner(" · ");
            int i = 0;
            for (var expr : output.values()) {
                Object value = row.get("c" + i++);
                if (value instanceof BigDecimal decimal) value = decimal.stripTrailingZeros().toPlainString();
                line.add(expr.label + "：" + Objects.toString(value, "—"));
            }
            lines.add(line.toString());
        }
        String info = grouped && group.isEmpty() ? "匹配 " + rows.getFirst().get("matched") + " 条"
                : "共 " + total + (grouped ? " 组" : " 条") + " · 第 " + page + "/" + ((Math.min(limit, total) - 1) / 10 + 1) + " 页";
        return new Answer(title + info, lines, List.of());
    }

    private String sources(List<Input> inputs) {
        var sql = new StringBuilder();
        for (int i = 0; i < inputs.size(); i++) {
            var input = inputs.get(i);
            require(input != null && input.path() != null);
            var source = catalog.get(input.path());
            if (source == null) throw new IllegalArgumentException("数据源不存在或没有查看权限。");
            String alias = "t" + i;
            String prefix = Character.toString('a' + i) + ".";
            String table = scope.relation(input.path(), source, args);
            if (i == 0) {
                require(input.left() == null && input.right() == null && !Boolean.TRUE.equals(input.outer()));
                sql.append(table).append(" ").append(alias);
                summary.add(prefix + source.title());
            } else {
                var left = fields.get(input.left());
                var right = source.fields().get(input.right());
                require(left != null && right != null);
                boolean outer = Boolean.TRUE.equals(input.outer());
                sql.append(outer ? " LEFT JOIN " : " JOIN ").append(table).append(" ").append(alias)
                        .append(" ON ").append(left.sql).append(" = ").append(alias).append(".").append(quote(right.column()));
                summary.add((outer ? "左关联 " : "关联 ") + prefix + source.title() + " (" + input.left() + "=" + prefix + input.right() + ")");
            }
            source.fields().forEach((name, f) -> fields.put(prefix + name, column(alias, f, inputs.size() == 1 ? "" : prefix)));
            if (fields.containsKey(prefix + "id")) stableOrder.add(fields.get(prefix + "id").sql);
        }
        return sql.toString();
    }

    private Expr column(String alias, FieldInfo f, String prefix) {
        return new Expr(alias + "." + quote(f.column()), prefix + f.label(), f.type());
    }

    static String quote(String name) {
        require(name.matches("[a-zA-Z_][a-zA-Z0-9_]*"));
        return "\"" + name + "\"";
    }

    private Expr field(String key) {
        require(key != null);
        var parts = key.split(":", -1);
        var f = fields.get(parts[0]);
        require(f != null);
        if (parts.length == 1) return f;
        require(parts.length == 2 && (Date.class.isAssignableFrom(f.type) || f.type == LocalDate.class || f.type == LocalDateTime.class));
        String pattern = switch (parts[1]) {
            case "day" -> "YYYY-MM-DD";
            case "month" -> "YYYY-MM";
            case "year" -> "YYYY";
            default -> throw invalid();
        };
        return new Expr("TO_CHAR(" + f.sql + ", '" + pattern + "')", f.label + ":" + parts[1], String.class);
    }

    private Expr metric(List<String> spec) {
        require(spec != null && (spec.size() == 2 || spec.size() == 5) && spec.stream().noneMatch(Objects::isNull));
        boolean star = spec.get(1).equals("*");
        var value = star ? new Expr("*", "全部", Long.class) : field(spec.get(1));
        String filter = "";
        String label = value.label;
        if (spec.size() == 5) {
            var test = condition(spec.subList(2, 5), false);
            filter = " FILTER (WHERE " + test.sql + ")";
            label = test.label + " · " + label;
        }
        String fn = spec.getFirst();
        if (fn.equals("percent")) {
            require(star && !filter.isEmpty());
            return new Expr("ROUND(100.0 * COUNT(*)" + filter + " / NULLIF(COUNT(*),0), 4)", "占比%(" + label + ")", BigDecimal.class);
        }
        require(!star || fn.equals("count"));
        String name = switch (fn) {
            case "count" -> "计数";
            case "distinct" -> "去重数";
            case "sum" -> "合计";
            case "avg" -> "平均";
            case "min" -> "最小";
            case "max" -> "最大";
            default -> throw invalid();
        };
        String sql = fn.equals("distinct") ? "COUNT(DISTINCT " + value.sql + ")" : fn + "(" + value.sql + ")";
        Class<?> type = switch (fn) {
            case "min", "max" -> value.type;
            default -> BigDecimal.class;
        };
        return new Expr(sql + filter, name + "(" + label + ")", type);
    }

    private Expr projected(String key) {
        int index = new ArrayList<>(output.keySet()).indexOf(key);
        require(index >= 0);
        var f = output.get(key);
        return new Expr("c" + index, f.label, f.type);
    }

    private String conditions(List<List<String>> tests, boolean after) {
        if (list(tests).isEmpty()) return "";
        var result = new StringJoiner(" AND ", " WHERE ", "");
        for (var spec : tests) {
            var condition = condition(spec, after);
            summary.add(condition.label);
            result.add(condition.sql);
        }
        return result.toString();
    }

    private Expr condition(List<String> spec, boolean after) {
        require(spec != null && spec.size() == 3 && spec.stream().noneMatch(Objects::isNull));
        var f = after ? projected(spec.getFirst()) : field(spec.getFirst());
        String op = spec.get(1);
        if (op.equals("null") || op.equals("notNull")) {
            boolean empty = op.equals("null");
            return new Expr(f.sql + (empty ? " IS NULL" : " IS NOT NULL"), f.label + (empty ? "为空" : "非空"), Boolean.class);
        }
        String raw = spec.get(2);
        require(!raw.isEmpty());
        String param = "v" + args.size();
        String symbol = switch (op) {
            case "eq" -> "=";
            case "ne" -> "<>";
            case "lt" -> "<";
            case "gt" -> ">";
            case "le" -> "<=";
            case "ge" -> ">=";
            case "contains" -> "包含";
            case "starts" -> "开头为";
            default -> throw invalid();
        };
        String sql;
        if (op.equals("contains") || op.equals("starts")) {
            require(f.type == String.class && question.contains(raw));
            args.put(param, (op.equals("contains") ? "%" : "") + raw.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%");
            sql = f.sql + " LIKE :" + param + " ESCAPE '!'";
        } else {
            args.put(param, typed(raw, f.type));
            sql = f.sql + " " + symbol + " :" + param;
        }
        return new Expr(sql, f.label + symbol + raw, Boolean.class);
    }

    private Object typed(String raw, Class<?> type) {
        if (type == String.class) {
            require(question.contains(raw) || List.of("1", "0", "成功", "失败").contains(raw)
                    || raw.matches("\\d{4}(-\\d{2}){0,2}"));
            return raw;
        }
        if (type == Boolean.class || type == boolean.class) {
            require(raw.equals("true") || raw.equals("false"));
            return Boolean.valueOf(raw);
        }
        if (type == LocalDate.class) return LocalDate.parse(raw);
        if (Date.class.isAssignableFrom(type) || type == LocalDateTime.class) {
            return Timestamp.valueOf(raw.length() == 10 ? raw + " 00:00:00" : raw);
        }
        return new BigDecimal(raw);
    }

    private String ordering(Plan plan, boolean grouped, int groups) {
        var keys = new ArrayList<String>();
        if (!list(plan.order()).isEmpty()) {
            var order = plan.order();
            require(order.size() == 2 && ("asc".equals(order.get(1)) || "desc".equals(order.get(1))));
            var key = grouped ? projected(order.getFirst()) : field(order.getFirst());
            boolean desc = order.get(1).equals("desc");
            keys.add((grouped ? key.sql : "sort_key") + (desc ? " DESC" : " ASC") + " NULLS LAST");
            summary.add("按" + key.label + (desc ? "降序" : "升序"));
        }
        for (int i = 0; i < (grouped ? groups : stableOrder.size()); i++) keys.add(grouped ? "c" + i : "k" + i + " DESC");
        return keys.isEmpty() ? "" : " ORDER BY " + String.join(", ", keys);
    }

    private static <T> List<T> list(List<T> value) {
        return value == null ? List.of() : value;
    }

    private static void require(boolean valid) {
        if (!valid) throw invalid();
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("无法确认查询字段或条件。");
    }
}
