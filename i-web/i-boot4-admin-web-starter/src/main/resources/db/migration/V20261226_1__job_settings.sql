INSERT INTO sys_menu (id, p_id, create_time, update_time, menu_name, first_sort,
                      permission_mark, module_path, dic_status, dic_type, dic_outer, dic_show)
SELECT 2026122900000000001, id, now(), now(), '配置任务', 30,
       'sys:job:configure', 'configure', '1', 'B', '0', '1'
FROM sys_menu WHERE permission_mark = 'sys:job:page';

INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT 2026122900000000002, 1, id FROM sys_menu WHERE permission_mark = 'sys:job:configure';
