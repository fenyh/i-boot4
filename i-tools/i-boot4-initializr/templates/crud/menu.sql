INSERT INTO sys_menu (id, p_id, create_time, update_time, menu_name, first_sort,
                      permission_mark, module_path, dic_status, dic_type, dic_outer, dic_show)
SELECT {{id}} + n, CASE WHEN n = 0 THEN 0 ELSE {{id}} END, now(), now(), label, n,
       'biz:{{key}}:' || action, CASE WHEN n = 0 THEN 'business/{{key}}' ELSE action END,
       '1', CASE WHEN n = 0 THEN 'M' ELSE 'B' END, '0', '1'
FROM (VALUES (0, '{{title}}', 'page'), (1, '新增', 'add'), (2, '编辑', 'update'), (3, '删除', 'del')) a(n, label, action);

INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT id, 1, id FROM sys_menu WHERE id BETWEEN {{id}} AND {{id}} + 3;
