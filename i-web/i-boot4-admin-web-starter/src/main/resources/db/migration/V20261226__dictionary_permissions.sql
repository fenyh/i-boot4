INSERT INTO sys_menu (id, p_id, create_time, update_time, menu_name, first_sort,
                      permission_mark, module_path, dic_status, dic_type, dic_outer, dic_show)
SELECT 2026122600000000000 + a.n, parent.id, now(), now(), a.label, 74 + a.n,
       'sys:dic:data:' || a.action, a.action, '1', 'B', '0', '1'
FROM sys_menu parent
CROSS JOIN (VALUES (1, '查询字典数据', 'get'), (2, '新增字典数据', 'add'),
                   (3, '修改字典数据', 'update'), (4, '删除字典数据', 'del')) a(n, label, action)
WHERE parent.permission_mark = 'sys:dic:type:page'
  AND NOT EXISTS (SELECT 1 FROM sys_menu WHERE permission_mark = 'sys:dic:data:' || a.action);

INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT id + 10, 1, id FROM sys_menu WHERE id BETWEEN 2026122600000000001 AND 2026122600000000004
  AND permission_mark LIKE 'sys:dic:data:%';
