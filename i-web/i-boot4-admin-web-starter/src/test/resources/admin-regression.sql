CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY,
    user_name VARCHAR(32),
    user_nick_name VARCHAR(32),
    department_id BIGINT,
    department_name VARCHAR(64),
    phone_num VARCHAR(11),
    dic_status VARCHAR(32),
    psd VARCHAR(255),
    remark VARCHAR(255),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    last_login_time TIMESTAMP,
    ip VARCHAR(64)
);

CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    role_id BIGINT
);

CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY,
    role_name VARCHAR(32),
    mark VARCHAR(32)
);

CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY,
    p_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL,
    update_time TIMESTAMP NOT NULL,
    menu_name VARCHAR(64),
    first_sort INTEGER,
    permission_mark VARCHAR(255),
    module_path VARCHAR(255),
    dic_status VARCHAR(32),
    dic_type VARCHAR(32),
    dic_outer VARCHAR(32),
    dic_show VARCHAR(32)
);

CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    UNIQUE (role_id, menu_id)
);

CREATE TABLE sys_file_detail (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    url VARCHAR(512),
    size BIGINT,
    filename VARCHAR(255),
    original_filename VARCHAR(255),
    base_path VARCHAR(255),
    path VARCHAR(255),
    ext VARCHAR(32),
    content_type VARCHAR(255),
    platform VARCHAR(32),
    hash_info VARCHAR(255),
    upload_id VARCHAR(255),
    upload_status INTEGER
);

INSERT INTO sys_user (id, user_name) VALUES
    (105, 'eve'), (101, 'alice'), (103, 'carol'), (102, 'bob');
INSERT INTO sys_role (id, role_name, mark) VALUES
    (1, 'admin', 'admin'), (2, 'members', 'members'), (3, 'other', 'other');
INSERT INTO sys_user_role (id, user_id, role_id) VALUES
    (1, 101, 2), (2, 103, 2), (3, 105, 2), (4, 102, 3), (5, 101, 1);
INSERT INTO sys_file_detail (id, create_time, url, size, original_filename, base_path, path, upload_id) VALUES
    (5001, '2026-11-08 12:00:00', '/file/alpha-1.txt', 10, 'alpha-1.txt', '/storage', 'alpha-1.txt', 'internal-1'),
    (5002, '2026-11-08 12:00:00', '/file/alpha-2.txt', 20, 'alpha-2.txt', '/storage', 'alpha-2.txt', 'internal-2'),
    (5003, '2026-11-08 13:00:00', '/file/bravo.txt', 30, 'bravo.txt', '/storage', 'bravo.txt', 'internal-3');

INSERT INTO sys_menu (id, p_id, create_time, update_time, permission_mark)
VALUES (7, 0, now(), now(), 'sys:dic:type:page');

CREATE TABLE sys_job (
    id bigint PRIMARY KEY, job_name varchar(128), job_desc varchar(255), dic_status varchar(32),
    job_cron varchar(255), job_status varchar(255), job_message varchar(512), job_time_consuming bigint,
    job_star_time timestamp, job_end_time timestamp, create_time timestamp, update_time timestamp
);
CREATE TABLE sys_job_record AS SELECT *, CAST(NULL AS varchar(255)) AS remark FROM sys_job;
INSERT INTO sys_menu (id, p_id, create_time, update_time, permission_mark)
VALUES (901, 0, now(), now(), 'sys:job:page');
