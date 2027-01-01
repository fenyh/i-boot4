package com.i.boot.admin.starter.controller;

import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.dto.SysUserOutDto;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static com.i.boot.admin.starter.controller.AssistantQuery.quote;

record AssistantScope(long userId, Supplier<List<SysUserOutDto>> online,
                      Supplier<List<Long>> currentMenus, Function<Boolean, List<Long>> roleMenus) {

    // 先限定每个源，再做 LEFT JOIN，避免在外层 WHERE 里丢掉没有关联记录的主表行。
    String relation(String path, AssistantCatalog.Source source, Map<String, Object> args) {
        String table = quote(source.table());
        if (!source.owner().isEmpty()) {
            args.put("owner", userId);
            return "(SELECT * FROM " + table + " WHERE " + quote(source.fields().get(source.owner()).column()) + " = :owner)";
        }
        args.put("adminMark", RoleTypeConstant.ADMIN.getCode());
        boolean admin = RoleTypeConstant.ADMIN.getUserId().equals(userId);
        String visible = admin ? "" : " WHERE mark <> :adminMark";
        return switch (path) {
            case "/sys/admin/role/page" -> "(SELECT * FROM sys_role" + visible + ")";
            case "/sys/admin/role/user/list" -> """
                    (SELECT u.*, ur.role_id FROM sys_user u
                     JOIN sys_user_role ur ON ur.user_id = u.id
                     JOIN (SELECT id FROM sys_role %s) r ON r.id = ur.role_id)
                    """.formatted(visible);
            case "/sys/admin/menu/list/user" -> "(SELECT * FROM sys_menu WHERE id IN " + ids(args, "mine", currentMenus.get()) + ")";
            case "/sys/admin/role/menu/get" -> """
                    (SELECT rm.* FROM sys_role_menu rm JOIN (SELECT id, mark FROM sys_role %s) r ON r.id = rm.role_id
                     WHERE (r.mark = :adminMark AND rm.menu_id IN %s) OR (r.mark <> :adminMark AND rm.menu_id IN %s))
                    """.formatted(visible, ids(args, "adminMenus", roleMenus.apply(true)), ids(args, "commonMenus", roleMenus.apply(false)));
            case "/sys/admin/online/page" -> {
                // Redis 会话不是用户表；保留会话快照与重复登录记录，交由 PostgreSQL 关联、统计。
                args.computeIfAbsent("online", k -> JsonMapper.builder().build().writeValueAsString(online.get()));
                String columns = source.fields().entrySet().stream().map(entry ->
                        quote(entry.getKey()) + " " + switch (entry.getValue().type().getSimpleName()) {
                            case "Long" -> "bigint";
                            case "Date" -> "timestamptz";
                            default -> "text";
                        }).collect(Collectors.joining(", "));
                String select = source.fields().entrySet().stream().map(entry ->
                        quote(entry.getKey()) + " AS " + quote(entry.getValue().column())).collect(Collectors.joining(", "));
                yield "(SELECT " + select + " FROM jsonb_to_recordset(CAST(:online AS jsonb)) AS session_data(" + columns + "))";
            }
            default -> table;
        };
    }

    private String ids(Map<String, Object> args, String key, List<Long> ids) {
        if (ids.isEmpty()) return "(NULL)";
        args.put(key, ids);
        return "(:" + key + ")";
    }
}
