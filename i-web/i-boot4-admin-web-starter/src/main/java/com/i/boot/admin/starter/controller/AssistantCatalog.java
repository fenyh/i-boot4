package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.admin.starter.annotation.AssistantTable;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.domain.*;
import com.i.boot.system.base.domain.*;
import com.i.boot.web.core.controller.SysFileController;
import com.i.boot.web.core.domain.SysFileDetail;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.ResolvableType;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;

final class AssistantCatalog {
    private static final Pattern SENSITIVE = Pattern.compile(
            "password|passwd|psd|secret|token|privateKey|apiKey|accessToken|refreshToken", Pattern.CASE_INSENSITIVE);

    record FieldInfo(String column, Class<?> type, String label) {}
    record Source(String title, String table, Map<String, FieldInfo> fields, String owner) {
        String description() {
            var names = new StringJoiner(", ");
            fields.forEach((name, field) -> names.add(name + ":" + field.type().getSimpleName()
                    + (field.label().equals(name) ? "" : "(" + field.label() + ")")));
            return title + " " + names;
        }
    }

    static Map<String, Source> discover(Map<RequestMappingInfo, HandlerMethod> routes, Predicate<String> granted, Predicate<String> role) {
        var catalog = new TreeMap<String, Source>();
        routes.forEach((route, handler) -> {
            var methods = route.getMethodsCondition().getMethods();
            if (!handler.hasMethodAnnotation(SaIgnore.class)
                    && (!hasRole(handler.getBeanType().getAnnotation(SaCheckRole.class), role)
                    || !hasRole(handler.getMethodAnnotation(SaCheckRole.class), role))) return;
            var permission = handler.getMethodAnnotation(SaCheckPermission.class);
            var parent = handler.getBeanType().getAnnotation(SaCheckPermission.class);
            if (!allowed(permission, granted) || !allowed(parent, granted)) return;
            for (String path : route.getPatternValues()) {
                if (!methods.equals(Set.of(RequestMethod.GET))
                        && !(path.equals("/sys/admin/online/page") && methods.equals(Set.of(RequestMethod.POST)))) continue;
                if (!path.matches("/[a-zA-Z0-9_/-]+")) continue;
                var custom = handler.getMethodAnnotation(AssistantTable.class);
                if (custom != null && permission == null && parent == null) continue;
                Class<?> entity = custom == null ? builtIn(handler, path, granted) : custom.value();
                if (entity == null) continue;
                var result = ResolvableType.forMethodReturnType(handler.getMethod(), handler.getBeanType());
                if (result.toClass() == PageResult.class || result.toClass() == List.class) result = result.getGeneric(0);
                var dto = result.toClass();
                if (entity == SysRoleMenu.class) dto = SysRoleMenu.class;
                var fields = columns(entity, dto);
                if (path.equals("/sys/admin/role/user/list")) fields.put("roleId", new FieldInfo("role_id", Long.class, "角色ID"));
                if (fields.isEmpty()) continue;
                String owner = custom == null ? "" : custom.owner();
                if (!owner.isEmpty() && !fields.containsKey(owner)) continue;
                var tag = handler.getBeanType().getAnnotation(Tag.class);
                String title = tag != null ? tag.name() : Arrays.stream(handler.getBeanType().getDeclaredMethods())
                        .map(m -> m.getAnnotation(OperationLog.class)).filter(Objects::nonNull)
                        .map(OperationLog::moduleName).findFirst().orElse(entity.getSimpleName());
                if (entity == SysRoleMenu.class) title = "角色菜单关联";
                if (path.equals("/sys/admin/role/user/list")) title = "角色成员";
                if (path.endsWith("/details")) title += "明细";
                catalog.put(path, new Source(title, entity.getAnnotation(Table.class).value(), fields, owner));
            }
        });
        return catalog;
    }

    private static Class<?> builtIn(HandlerMethod handler, String path, Predicate<String> granted) {
        if (SysFileController.class.isAssignableFrom(handler.getBeanType())) {
            return path.endsWith("/page") && granted.test("sys:file:page") ? SysFileDetail.class : null;
        }
        if (!handler.getBeanType().getPackageName().equals(AssistantCatalog.class.getPackageName())) return null;
        return switch (path) {
            case "/sys/admin/user/page", "/sys/admin/online/page" -> SysUser.class;
            case "/sys/admin/role/page" -> SysRole.class;
            case "/sys/admin/role/user/list" -> granted.test("sys:role:user:add") ? SysUser.class : null;
            case "/sys/admin/role/menu/get" -> SysRoleMenu.class;
            case "/sys/admin/menu/list", "/sys/admin/menu/list/user" -> SysMenu.class;
            case "/sys/admin/department/page" -> SysDepartment.class;
            case "/sys/admin/post/page" -> SysPost.class;
            case "/sys/admin/area/get" -> granted.test("sys:area:get") ? AreaTree.class : null;
            case "/sys/admin/dic/type/page" -> SysDicType.class;
            case "/sys/admin/dic/type/list" -> granted.test("sys:dic:type:page") ? SysDicData.class : null;
            case "/sys/admin/login/log/page" -> SysLoginLog.class;
            case "/sys/admin/operation/log/page", "/sys/admin/operation/log/get" -> SysOperationLog.class;
            case "/sys/admin/job/page" -> SysJob.class;
            case "/sys/admin/job/record/page" -> SysJobRecord.class;
            case "/sys/admin/notice/page" -> SysNotice.class;
            case "/sys/admin/param/page" -> SysParam.class;
            case "/sys/admin/sentinel/rule/page" -> SysSentinelRule.class;
            case "/sys/admin/rate/limit/rule/page" -> SysRateLimitRule.class;
            default -> null;
        };
    }

    private static boolean hasRole(SaCheckRole check, Predicate<String> role) {
        if (check == null) return true;
        var roles = Arrays.stream(check.value());
        return check.mode() == SaMode.OR ? roles.anyMatch(role) : roles.allMatch(role);
    }

    private static boolean allowed(SaCheckPermission check, Predicate<String> granted) {
        if (check == null) return true;
        var marks = Arrays.stream(check.value());
        return check.mode() == SaMode.OR ? marks.anyMatch(granted) : marks.allMatch(granted);
    }

    // 只开放实体真实列与当前权限下返回 DTO 的交集。
    private static Map<String, FieldInfo> columns(Class<?> entity, Class<?> dto) {
        Map<String, FieldInfo> fields = new LinkedHashMap<>();
        ReflectionUtils.doWithFields(dto, field -> {
            Field db = ReflectionUtils.findField(entity, field.getName());
            if (db == null || Modifier.isStatic(db.getModifiers()) || field.isAnnotationPresent(JsonIgnore.class)) return;
            var column = db.getAnnotation(Column.class);
            if (column != null && column.ignore()) return;
            var json = field.getAnnotation(JsonProperty.class);
            if (json != null && json.access() == JsonProperty.Access.WRITE_ONLY) return;
            String name = json != null && !json.value().isEmpty() ? json.value() : field.getName();
            if (SENSITIVE.matcher(db.getName()).matches() || SENSITIVE.matcher(name).matches()) return;
            var schema = field.getAnnotation(Schema.class);
            String label = schema == null || schema.description().isBlank() ? name : schema.description();
            String sql = column != null && !column.value().isEmpty() ? column.value() : StrUtil.toUnderlineCase(db.getName());
            fields.put(name, new FieldInfo(sql, db.getType(), label));
        });
        return fields;
    }
}
