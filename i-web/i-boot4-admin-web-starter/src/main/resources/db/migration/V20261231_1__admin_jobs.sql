UPDATE sys_menu SET menu_name = '定时任务管理' WHERE permission_mark = 'sys:job:page';

ALTER TABLE sys_job ADD COLUMN job_param varchar(1024);
CREATE UNIQUE INDEX uk_sys_job_name ON sys_job(job_name);
CREATE INDEX idx_job_record_name_id ON sys_job_record(job_name, id DESC);

INSERT INTO sys_menu (id, p_id, create_time, update_time, menu_name, first_sort,
                      permission_mark, module_path, dic_status, dic_type, dic_outer, dic_show)
SELECT 2026122900000000001, id, now(), now(), '配置任务', 30,
       'sys:job:configure', 'configure', '1', 'B', '0', '1'
FROM sys_menu WHERE permission_mark = 'sys:job:page';

INSERT INTO sys_role_menu (id, role_id, menu_id)
SELECT 2026122900000000002, r.id, m.id
FROM sys_role r CROSS JOIN sys_menu m
WHERE r.mark = 'admin' AND m.permission_mark = 'sys:job:configure';
