INSERT INTO "sys_menu" ("id", "p_id", "create_time", "update_time", "menu_name", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show")
VALUES (2026110800000000001, 1774988797961625601, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, '文件管理', 12,
        'sys:file:page', 'system/file', '1', 'M', '0', '1');

INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (2026110800000000002, 1, 2026110800000000001);
