CREATE TABLE "area_tree"
(
    "id"     int8                                       NOT NULL,
    "p_code" int4                                       NOT NULL,
    "name"   varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "code"   int4                                       NOT NULL,
    "level"  int4                                       NOT NULL DEFAULT 0
)
;

CREATE TABLE "sys_data_scope_rule"
(
    "id"              int8                                        NOT NULL,
    "key"             varchar(64) COLLATE "pg_catalog"."default"  NOT NULL,
    "tableName"       varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
    "columnName"      varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
    "operator"        varchar(64) COLLATE "pg_catalog"."default"  NOT NULL,
    "sql"             varchar(255) COLLATE "pg_catalog"."default",
    "value"           varchar(255) COLLATE "pg_catalog"."default",
    "sort"            int4 DEFAULT 1,
    "user_or_role_id" int8                                        NOT NULL,
    "remark"          varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_data_scope_rule"."key" IS '数据权限规则键';
COMMENT ON COLUMN "sys_data_scope_rule"."tableName" IS '表名';
COMMENT ON COLUMN "sys_data_scope_rule"."columnName" IS '列表';
COMMENT ON COLUMN "sys_data_scope_rule"."operator" IS '操作符';
COMMENT ON COLUMN "sys_data_scope_rule"."sql" IS 'sql';
COMMENT ON COLUMN "sys_data_scope_rule"."value" IS '值';
COMMENT ON COLUMN "sys_data_scope_rule"."sort" IS '排序';
COMMENT ON COLUMN "sys_data_scope_rule"."user_or_role_id" IS '用户或角色id';
COMMENT ON COLUMN "sys_data_scope_rule"."remark" IS '说明';

CREATE TABLE "sys_department"
(
    "id"                    int8                                       NOT NULL,
    "remark"                varchar(255) COLLATE "pg_catalog"."default",
    "create_time"           timestamp(6)                               NOT NULL,
    "update_time"           timestamp(6)                               NOT NULL,
    "p_id"                  int8 DEFAULT 0,
    "department_name"       varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "first_sort"            int4 DEFAULT 1,
    "department_head_name"  varchar(64) COLLATE "pg_catalog"."default",
    "department_head_phone" varchar(11) COLLATE "pg_catalog"."default",
    "department_head_mail"  varchar(128) COLLATE "pg_catalog"."default",
    "dic_status"            varchar(32) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "sys_department"."id" IS 'id';
COMMENT ON COLUMN "sys_department"."remark" IS '备注';
COMMENT ON COLUMN "sys_department"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_department"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_department"."p_id" IS '上级部门id(顶级部门为0)';
COMMENT ON COLUMN "sys_department"."department_name" IS '部门名称';
COMMENT ON COLUMN "sys_department"."first_sort" IS '排序';
COMMENT ON COLUMN "sys_department"."department_head_name" IS '负责人';
COMMENT ON COLUMN "sys_department"."department_head_phone" IS '联系电话';
COMMENT ON COLUMN "sys_department"."department_head_mail" IS '邮箱';
COMMENT ON COLUMN "sys_department"."dic_status" IS '1可用，0不可用';
COMMENT ON TABLE "sys_department" IS '部门信息表';


INSERT INTO "sys_department" ("id", "remark", "create_time", "update_time", "p_id", "department_name", "first_sort",
                              "department_head_name", "department_head_phone", "department_head_mail", "dic_status")
VALUES (1, NULL, '2025-11-13 10:06:21', '2025-11-13 10:06:25', 0, 'IBoot', 0, 'IBoot', '13100000001',
        'demo@example.invalid', '1');
INSERT INTO "sys_department" ("id", "remark", "create_time", "update_time", "p_id", "department_name", "first_sort",
                              "department_head_name", "department_head_phone", "department_head_mail", "dic_status")
VALUES (2, NULL, '2024-05-23 09:40:18.279', '2024-05-30 14:51:14.59', 1, 'GD', 1, 'GD负责人', '13588888888',
        'demo@example.invalid', '1');
INSERT INTO "sys_department" ("id", "remark", "create_time", "update_time", "p_id", "department_name", "first_sort",
                              "department_head_name", "department_head_phone", "department_head_mail", "dic_status")
VALUES (199444422330343424, NULL, '2024-10-03 21:41:55.78512', '2024-10-03 21:41:55.78512', 2, '研发中心', 10, 'dev',
        '13888888888', 'demo@example.invalid', '1');


CREATE TABLE "sys_dic_data"
(
    "id"            int8                                       NOT NULL,
    "remark"        varchar(255) COLLATE "pg_catalog"."default",
    "create_time"   timestamp(6)                               NOT NULL,
    "update_time"   timestamp(6)                               NOT NULL,
    "dic_type_code" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "first_sort"    int4                                      DEFAULT 1,
    "dic_name"      varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_value"     varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_status"    varchar(1) COLLATE "pg_catalog"."default" DEFAULT 1
)
;
COMMENT ON COLUMN "sys_dic_data"."id" IS 'id';
COMMENT ON COLUMN "sys_dic_data"."remark" IS '备注';
COMMENT ON COLUMN "sys_dic_data"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_dic_data"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_dic_data"."dic_type_code" IS '字典类型';
COMMENT ON COLUMN "sys_dic_data"."first_sort" IS '排序';
COMMENT ON COLUMN "sys_dic_data"."dic_name" IS '字典显示名';
COMMENT ON COLUMN "sys_dic_data"."dic_value" IS '字典值';
COMMENT ON COLUMN "sys_dic_data"."dic_status" IS '是否可用状态(1可用，0不可用)';
COMMENT ON TABLE "sys_dic_data" IS '数据字典表';


INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774800290709532674, '', '2024-04-01 22:05:38.158', '2024-04-01 22:05:38.158', 'sys_show_code', 2, '不显示',
        '0', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774800331151011841, '', '2024-04-01 22:05:47.8', '2024-04-01 22:05:47.8', 'sys_show_code', 1, '显示', '1',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774991632908537858, '', '2024-04-02 10:45:57.694', '2024-04-02 10:45:57.696', 'sys_yes_no', 1, '是', '1', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774992603243991041, '', '2024-04-02 10:49:49.038', '2024-04-02 10:49:49.038', 'sys_menu_type', 1, '目录', 'C',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774992638820077570, '', '2024-04-02 10:49:57.521', '2024-04-02 10:49:57.521', 'sys_menu_type', 2, '菜单', 'M',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774992664719904770, '', '2024-04-02 10:50:03.695', '2024-04-02 10:50:03.695', 'sys_menu_type', 2, '按钮', 'B',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1792208792884002817, '34343', '2024-05-19 23:00:48.51', '2024-05-20 15:34:06.623', '111', 23, '2', '22', '0');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1792492205826306050, NULL, '2024-05-20 17:46:59.421', '2024-05-20 17:46:59.421', 'sys_is_outer', 1, '是', '1',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1792492245458284546, NULL, '2024-05-20 17:47:08.869', '2024-05-20 17:47:08.869', 'sys_is_outer', 1, '否', '0',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1796427753846652930, NULL, '2024-05-31 14:25:27.189', '2024-05-31 14:25:27.189', 'sys_notice_type', 1, '通知',
        '1', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1796427783848509441, NULL, '2024-05-31 14:25:34.342', '2024-05-31 14:25:34.342', 'sys_notice_type', 2, '公告',
        '2', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (168231160108777472, '', '2024-07-09 18:31:34.161222', '2024-07-09 18:31:34.161222', 'sys_limit_type', 1,
        '单机单交易流控', '1', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (168231204778115072, '', '2024-07-09 18:31:44.804613', '2024-07-09 18:31:44.804613', 'sys_limit_type', 2,
        '全局单交易流控', '2', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774991668040028162, '', '2024-04-02 10:46:06.068', '2024-08-04 21:10:01.263186', 'sys_yes_no', 2, '否', '0',
        '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (193443181645225984, NULL, '2024-09-17 08:15:08.512005', '2024-09-17 08:15:08.512005', 'sys_sentinel_rule', 1,
        '热点缓存', 'HOT', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (193443233075781632, NULL, '2024-09-17 08:15:20.767596', '2024-09-17 08:15:20.767596', 'sys_sentinel_rule', 2,
        '熔断', 'OUT', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (193648090944593920, NULL, '2024-09-17 21:49:22.692305', '2024-09-19 10:34:39.456293', 'sys_job_status', 1,
        '运行中', 'RUNNING', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (193648235056685056, NULL, '2024-09-17 21:49:57.048285', '2024-09-19 10:34:39.456293', 'sys_job_status', 3,
        '失败', 'FAIL', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (193648161199185920, NULL, '2024-09-17 21:49:39.438748', '2024-09-19 10:34:39.456293', 'sys_job_status', 2,
        '成功', 'SUCCESS', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774798913740500993, '', '2024-04-01 22:00:09.863', '2024-09-20 22:59:52.771245', 'sys_status_code', 1, '可用',
        '1', '1');
INSERT INTO "sys_dic_data" ("id", "remark", "create_time", "update_time", "dic_type_code", "first_sort", "dic_name",
                            "dic_value", "dic_status")
VALUES (1774798972829855746, '', '2024-04-01 22:00:23.95', '2024-09-20 22:59:52.771245', 'sys_status_code', 2, '不可用',
        '0', '1');


CREATE TABLE "sys_dic_type"
(
    "id"          int8                                       NOT NULL,
    "remark"      varchar(255) COLLATE "pg_catalog"."default",
    "create_time" timestamp(6)                               NOT NULL,
    "update_time" timestamp(6)                               NOT NULL,
    "dic_status"  varchar(1) COLLATE "pg_catalog"."default" DEFAULT 1,
    "code"        varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "is_system"   varchar(1) COLLATE "pg_catalog"."default" DEFAULT 1,
    "dic_name"    varchar(32) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "sys_dic_type"."id" IS 'id';
COMMENT ON COLUMN "sys_dic_type"."remark" IS '备注';
COMMENT ON COLUMN "sys_dic_type"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_dic_type"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_dic_type"."dic_status" IS '是否可用状态(1可用，0不可用)';
COMMENT ON COLUMN "sys_dic_type"."code" IS '字典编码';
COMMENT ON COLUMN "sys_dic_type"."is_system" IS '是否系统内置（1是，0不是）';
COMMENT ON COLUMN "sys_dic_type"."dic_name" IS '名称';
COMMENT ON TABLE "sys_dic_type" IS '字典类型';


INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1774800235978059777, '', '2024-04-01 22:05:25.108', '2024-04-01 22:05:25.108', '1', 'sys_show_code', '1',
        '是否显示');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1774992287274487809, '是否', '2024-04-02 10:48:33.706', '2024-04-02 10:48:33.706', '1', 'sys_yes_no', '1',
        '是否');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1774992540094550017, '目录C，菜单M，按钮B', '2024-04-02 10:49:33.983', '2024-04-02 10:49:33.983', '1',
        'sys_menu_type', '1', '菜单类型');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1792492041795465217, NULL, '2024-05-20 17:46:20.313', '2024-05-20 17:46:20.313', '1', 'sys_is_outer', '1',
        '菜单是否外链');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1796427631087763458, NULL, '2024-05-31 14:24:57.92', '2024-05-31 14:24:57.92', '1', 'sys_notice_type', '1',
        '通知类型');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (168224071303004160, NULL, '2024-07-09 18:03:24.051628', '2024-07-09 18:03:24.051628', '1', 'sys_limit_type',
        '1', '流控类型');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (193443067144921088, NULL, '2024-09-17 08:14:41.207807', '2024-09-17 08:14:41.207807', '1', 'sys_sentinel_rule',
        '1', '热点及熔断');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (193647877794258944, NULL, '2024-09-17 21:48:31.869904', '2024-09-19 10:34:39.458444', '1', 'sys_job_status',
        '1', '定时任务状态');
INSERT INTO "sys_dic_type" ("id", "remark", "create_time", "update_time", "dic_status", "code", "is_system", "dic_name")
VALUES (1774798808664797185, '', '2024-04-01 21:59:44.811', '2024-09-20 22:59:52.777111', '1', 'sys_status_code', '1',
        '可用状态');


CREATE TABLE "sys_file_detail"
(
    "id"                int8         NOT NULL,
    "create_time"       timestamp(6) NOT NULL,
    "url"               varchar(255) COLLATE "pg_catalog"."default",
    "size"              int8 DEFAULT 0,
    "filename"          varchar(255) COLLATE "pg_catalog"."default",
    "original_filename" varchar(255) COLLATE "pg_catalog"."default",
    "base_path"         varchar(255) COLLATE "pg_catalog"."default",
    "path"              varchar(255) COLLATE "pg_catalog"."default",
    "ext"               varchar(32) COLLATE "pg_catalog"."default",
    "content_type"      varchar COLLATE "pg_catalog"."default",
    "platform"          varchar(32) COLLATE "pg_catalog"."default",
    "hash_info"         varchar(255) COLLATE "pg_catalog"."default",
    "upload_id"         varchar(255) COLLATE "pg_catalog"."default",
    "upload_status"     int4
)
;
COMMENT ON COLUMN "sys_file_detail"."id" IS 'id';
COMMENT ON COLUMN "sys_file_detail"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_file_detail"."url" IS '文件访问地址';
COMMENT ON COLUMN "sys_file_detail"."size" IS '文件大小，单位字节';
COMMENT ON COLUMN "sys_file_detail"."filename" IS '文件名称';
COMMENT ON COLUMN "sys_file_detail"."original_filename" IS '原始文件名';
COMMENT ON COLUMN "sys_file_detail"."base_path" IS '基础存储路径';
COMMENT ON COLUMN "sys_file_detail"."path" IS '存储路径';
COMMENT ON COLUMN "sys_file_detail"."ext" IS '文件扩展名';
COMMENT ON COLUMN "sys_file_detail"."content_type" IS 'MIME类型';
COMMENT ON COLUMN "sys_file_detail"."platform" IS '存储平台';
COMMENT ON COLUMN "sys_file_detail"."hash_info" IS '哈希信息';
COMMENT ON COLUMN "sys_file_detail"."upload_id" IS '上传ID，仅在手动分片上传时使用';
COMMENT ON COLUMN "sys_file_detail"."upload_status" IS '上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成';
COMMENT ON TABLE "sys_file_detail" IS '统一文件';


CREATE TABLE "sys_file_part_detail"
(
    "id"          int8         NOT NULL,
    "create_time" timestamp(6) NOT NULL,
    "platform"    varchar(32) COLLATE "pg_catalog"."default",
    "upload_id"   varchar(255) COLLATE "pg_catalog"."default",
    "e_tag"       varchar(255) COLLATE "pg_catalog"."default",
    "part_number" int4,
    "part_size"   int8 DEFAULT 0,
    "hash_info"   varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_file_part_detail"."id" IS 'id';
COMMENT ON COLUMN "sys_file_part_detail"."create_time" IS '创建时间';
COMMENT ON TABLE "sys_file_part_detail" IS '分片文件';


CREATE TABLE "sys_job"
(
    "id"                 int8                                        NOT NULL,
    "job_name"           varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
    "job_desc"           varchar(255) COLLATE "pg_catalog"."default",
    "dic_status"         varchar(32) COLLATE "pg_catalog"."default"  DEFAULT 1,
    "job_message"        varchar(512) COLLATE "pg_catalog"."default",
    "job_star_time"      timestamptz(6),
    "job_end_time"       timestamptz(6),
    "remark"             varchar(255) COLLATE "pg_catalog"."default",
    "create_time"        timestamp(6)                                NOT NULL,
    "update_time"        timestamp(6)                                NOT NULL,
    "job_cron"           varchar(255) COLLATE "pg_catalog"."default",
    "job_status"         varchar(255) COLLATE "pg_catalog"."default" DEFAULT 1,
    "job_time_consuming" int8,
    "exec_machine_ip"    varchar(64) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_job"."job_name" IS '定时任务名称';
COMMENT ON COLUMN "sys_job"."job_desc" IS '定时任务描述';
COMMENT ON COLUMN "sys_job"."dic_status" IS '定时任务状态，1开启，0关闭';
COMMENT ON COLUMN "sys_job"."job_message" IS '失败原因';
COMMENT ON COLUMN "sys_job"."job_star_time" IS '最后一次开始时间';
COMMENT ON COLUMN "sys_job"."job_end_time" IS '最后一次结束时间';
COMMENT ON COLUMN "sys_job"."remark" IS '备注';
COMMENT ON COLUMN "sys_job"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_job"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_job"."job_cron" IS 'cron表达式';
COMMENT ON COLUMN "sys_job"."job_status" IS '1运行中，2运行成功，3运行失败';
COMMENT ON COLUMN "sys_job"."job_time_consuming" IS '耗时';
COMMENT ON COLUMN "sys_job"."exec_machine_ip" IS '允许机器ip';

CREATE TABLE "sys_job_record"
(
    "id"                 int8         NOT NULL,
    "job_name"           varchar(128) COLLATE "pg_catalog"."default",
    "job_desc"           varchar(255) COLLATE "pg_catalog"."default",
    "job_message"        varchar(512) COLLATE "pg_catalog"."default",
    "job_star_time"      timestamptz(6),
    "job_end_time"       timestamptz(6),
    "remark"             varchar(255) COLLATE "pg_catalog"."default",
    "create_time"        timestamp(6) NOT NULL,
    "update_time"        timestamp(6) NOT NULL,
    "job_cron"           varchar(255) COLLATE "pg_catalog"."default",
    "job_status"         varchar(255) COLLATE "pg_catalog"."default" DEFAULT 1,
    "job_time_consuming" int8                                        DEFAULT 0,
    "exec_machine_ip"    varchar(64) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_job_record"."job_name" IS '定时任务名称';
COMMENT ON COLUMN "sys_job_record"."job_desc" IS '定时任务描述';
COMMENT ON COLUMN "sys_job_record"."job_message" IS '失败原因';
COMMENT ON COLUMN "sys_job_record"."job_star_time" IS '开始时间';
COMMENT ON COLUMN "sys_job_record"."job_end_time" IS '结束时间';
COMMENT ON COLUMN "sys_job_record"."remark" IS '备注';
COMMENT ON COLUMN "sys_job_record"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_job_record"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_job_record"."job_cron" IS 'cron表达式';
COMMENT ON COLUMN "sys_job_record"."job_status" IS '1运行中，2运行成功，3运行失败';
COMMENT ON COLUMN "sys_job_record"."job_time_consuming" IS '耗时';
COMMENT ON COLUMN "sys_job_record"."exec_machine_ip" IS '执行机器ip';


CREATE TABLE "sys_login_log"
(
    "id"               int8                                       NOT NULL,
    "remark"           varchar(255) COLLATE "pg_catalog"."default",
    "create_time"      timestamp(6)                               NOT NULL,
    "login_user_name"  varchar(64) COLLATE "pg_catalog"."default",
    "browser"          varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "operating_system" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "login_status"     varchar(32) COLLATE "pg_catalog"."default",
    "operating_info"   varchar(512) COLLATE "pg_catalog"."default",
    "time_consuming"   int8                                       NOT NULL,
    "ip"               varchar(64) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_login_log"."id" IS 'id';
COMMENT ON COLUMN "sys_login_log"."remark" IS '备注';
COMMENT ON COLUMN "sys_login_log"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_login_log"."login_user_name" IS '登录人';
COMMENT ON COLUMN "sys_login_log"."browser" IS '浏览器';
COMMENT ON COLUMN "sys_login_log"."operating_system" IS '操作系统';
COMMENT ON COLUMN "sys_login_log"."login_status" IS '登录状态';
COMMENT ON COLUMN "sys_login_log"."operating_info" IS '操作信息';
COMMENT ON COLUMN "sys_login_log"."time_consuming" IS '消耗时间';
COMMENT ON COLUMN "sys_login_log"."ip" IS 'ip';
COMMENT ON TABLE "sys_login_log" IS '登录日志';

CREATE TABLE "sys_menu"
(
    "id"              int8                                       NOT NULL,
    "p_id"            int8                                       NOT NULL,
    "remark"          varchar(255) COLLATE "pg_catalog"."default",
    "create_time"     timestamp(6)                               NOT NULL,
    "update_time"     timestamp(6)                               NOT NULL,
    "menu_name"       varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "pic"             varchar(255) COLLATE "pg_catalog"."default",
    "first_sort"      int4 DEFAULT 1,
    "permission_mark" varchar(255) COLLATE "pg_catalog"."default",
    "module_path"     varchar(255) COLLATE "pg_catalog"."default",
    "dic_status"      varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_type"        varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_outer"       varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_show"        varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "outer_url"       varchar(512) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_menu"."id" IS 'id';
COMMENT ON COLUMN "sys_menu"."p_id" IS '父id';
COMMENT ON COLUMN "sys_menu"."remark" IS '备注';
COMMENT ON COLUMN "sys_menu"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_menu"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_menu"."menu_name" IS '菜单名称';
COMMENT ON COLUMN "sys_menu"."pic" IS '菜单图标';
COMMENT ON COLUMN "sys_menu"."first_sort" IS '排序';
COMMENT ON COLUMN "sys_menu"."permission_mark" IS '权限标识';
COMMENT ON COLUMN "sys_menu"."module_path" IS '组件路径';
COMMENT ON COLUMN "sys_menu"."dic_status" IS '状态字段value';
COMMENT ON COLUMN "sys_menu"."dic_type" IS '类型字段value(菜单类型（C目录，M菜单，B按钮）)';
COMMENT ON COLUMN "sys_menu"."dic_outer" IS '是否外链(1是，0不是)';
COMMENT ON COLUMN "sys_menu"."dic_show" IS '显示字典（1显示，0隐藏）';
COMMENT ON COLUMN "sys_menu"."outer_url" IS '外链URL';
COMMENT ON TABLE "sys_menu" IS '菜单';



INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795991922514288642, 1774989413723201537, NULL, '2024-05-30 09:33:36.902', '2024-05-30 14:25:54.001', '修改',
        NULL, 33, 'sys:menu:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795992808292573186, 1774989171070132225, NULL, '2024-05-30 09:37:08.087', '2024-05-30 14:24:14.26', '新增',
        NULL, 11, 'sys:user:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795994302542733313, 1774989299571023873, NULL, '2024-05-30 09:43:04.344', '2024-05-30 14:25:14.691', '删除',
        NULL, 22, 'sys:role:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795992924915195905, 1774989171070132225, NULL, '2024-05-30 09:37:35.892', '2024-05-30 14:24:26.089', '修改',
        NULL, 12, 'sys:user:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795995873171169282, 1774989613409820673, NULL, '2024-05-30 09:49:18.811', '2024-05-30 14:28:17.135', '修改',
        NULL, 73, 'sys:dic:type:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796020451943604225, 1774989613409820673, NULL, '2024-05-30 11:26:58.848', '2024-05-30 14:28:23.338', '详情',
        NULL, 74, 'sys:dic:type:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795993084961447937, 1774989171070132225, NULL, '2024-05-30 09:38:14.05', '2024-05-30 14:24:33.629', '删除',
        NULL, 13, 'sys:user:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795993197796614145, 1774989171070132225, NULL, '2024-05-30 09:38:40.953', '2024-05-30 14:24:40.394', '详情',
        NULL, 14, 'sys:user:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795993317200060418, 1774989171070132225, NULL, '2024-05-30 09:39:09.42', '2024-05-30 14:24:47.287', '重置密码',
        NULL, 15, 'sys:user:reset', 'reset', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795993520246317057, 1774989171070132225, NULL, '2024-05-30 09:39:57.831', '2024-05-30 14:24:53.325',
        '修改状态', NULL, 16, 'sys:user:changeStatus', 'changeStatus', '1', 'B', '0', '0', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795993652924735489, 1774989299571023873, NULL, '2024-05-30 09:40:29.463', '2024-05-30 14:25:09.061', '新增',
        NULL, 21, 'sys:role:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795994170308911106, 1774989299571023873, NULL, '2024-05-30 09:42:32.816', '2024-05-30 14:25:21.586', '修改',
        NULL, 23, 'sys:role:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795994473108299777, 1774989299571023873, NULL, '2024-05-30 09:43:45.009', '2024-05-30 14:25:27.278', '详情',
        NULL, 24, 'sys:role:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795994849459003394, 1774989299571023873, NULL, '2024-05-30 09:45:14.739', '2024-05-30 14:25:34.376',
        '分配用户', NULL, 25, 'sys:role:user:add', 'userAdd', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795990490100752385, 1774989413723201537, '', '2024-05-30 09:27:55.386', '2024-05-30 14:25:43.911', '新增', '',
        31, 'sys:menu:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795990833442283521, 1774989413723201537, NULL, '2024-05-30 09:29:17.248', '2024-05-30 14:25:49.501', '删除',
        NULL, 32, 'sys:menu:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795992072091557890, 1774989413723201537, NULL, '2024-05-30 09:34:12.564', '2024-05-30 14:25:59.238', '详情',
        NULL, 34, 'sys:menu:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021614621450242, 1796021541133049858, NULL, '2024-05-30 11:31:36.05', '2024-05-30 14:26:41.527', '新增',
        NULL, 51, 'sys:param:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021678756552705, 1796021541133049858, NULL, '2024-05-30 11:31:51.343', '2024-05-30 14:26:46.803', '删除',
        NULL, 52, 'sys:param:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021741490757633, 1796021541133049858, NULL, '2024-05-30 11:32:06.3', '2024-05-30 14:26:52.729', '修改',
        NULL, 53, 'sys:param:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021805789437953, 1796021541133049858, NULL, '2024-05-30 11:32:21.631', '2024-05-30 14:26:58.573', '详情',
        NULL, 53, 'sys:param:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1795995788874047489, 1774989613409820673, NULL, '2024-05-30 09:48:58.715', '2024-05-30 14:28:02.652', '新增',
        NULL, 71, 'sys:dic:type:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796020147999170561, 1774989613409820673, NULL, '2024-05-30 11:25:46.38', '2024-05-30 14:28:10.195', '删除',
        NULL, 72, 'sys:dic:type:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021299180429314, 1796021232914620418, NULL, '2024-05-30 11:30:20.845', '2024-05-30 15:47:11.549', '详情',
        NULL, 103, 'sys:operation:log:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060194748194818, 1796060128213950466, NULL, '2024-05-30 14:04:54.271', '2024-05-30 14:26:13.509', '新增',
        NULL, 41, 'sys:department:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060260783316993, 1796060128213950466, NULL, '2024-05-30 14:05:10.014', '2024-05-30 14:26:20.295', '删除',
        NULL, 42, 'sys:department:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060334884085762, 1796060128213950466, NULL, '2024-05-30 14:05:27.681', '2024-05-30 14:26:27.226', '修改',
        NULL, 43, 'sys:department:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060416408772609, 1796060128213950466, NULL, '2024-05-30 14:05:47.119', '2024-05-30 14:26:32.006', '详情',
        NULL, 44, 'sys:department:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796061012297736193, 1796060953715892226, NULL, '2024-05-30 14:08:09.19', '2024-05-30 14:27:23.404', '新增',
        NULL, 61, 'sys:area:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796061148277071874, 1796060953715892226, NULL, '2024-05-30 14:08:41.609', '2024-05-30 14:27:31.268', '删除',
        NULL, 62, 'sys:area:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796061083537989634, 1796060953715892226, NULL, '2024-05-30 14:08:26.174', '2024-05-30 14:27:42.196', '修改',
        NULL, 63, 'sys:area:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796059706652844033, 1796022172430327809, NULL, '2024-05-30 14:02:57.902', '2024-05-30 14:28:51.468', '新增',
        NULL, 81, 'sys:notice:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796059876866088961, 1796022172430327809, NULL, '2024-05-30 14:03:38.48', '2024-05-30 14:29:01.023', '删除',
        NULL, 82, 'sys:notice:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796059796327063553, 1796022172430327809, NULL, '2024-05-30 14:03:19.279', '2024-05-30 14:29:07.889', '修改',
        NULL, 83, 'sys:notice:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796059961490366466, 1796022172430327809, NULL, '2024-05-30 14:03:58.657', '2024-05-30 14:29:15.33', '详情',
        NULL, 84, 'sys:notice:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796085528562458626, 1796085420441690114, NULL, '2024-05-30 15:45:34.322', '2024-05-30 15:45:34.322', '新增',
        NULL, 91, 'sys:post:add', 'add', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796085598330511361, 1796085420441690114, NULL, '2024-05-30 15:45:50.956', '2024-05-30 15:45:50.956', '删除',
        NULL, 92, 'sys:post:del', 'del', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796085670606757889, 1796085420441690114, NULL, '2024-05-30 15:46:08.188', '2024-05-30 15:46:08.188', '修改',
        NULL, 93, 'sys:post:update', 'update', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796085769583943681, 1796085420441690114, NULL, '2024-05-30 15:46:31.786', '2024-05-30 15:46:31.786', '详情',
        NULL, 94, 'sys:post:get', 'get', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796094414543556609, 1774989299571023873, NULL, '2024-05-30 16:20:52.905', '2024-05-30 16:20:52.905',
        '菜单授权', NULL, 26, 'sys:role:menu:add', 'menuAdd', '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796097853411463169, 0, NULL, '2024-05-30 16:34:32.803', '2024-05-30 16:34:39.182', '系统监控', NULL, 3,
        'sys:monitor', 'monitor', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060128213950466, 1774988797961625601, NULL, '2024-05-30 14:04:38.409', '2024-08-07 23:01:27.565166',
        '部门管理', NULL, 4, 'sys:department:page', 'system/dept', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1774988797961625601, 0, '', '2024-04-02 10:34:41.789', '2024-08-07 22:24:54.264596', '系统管理', '', 2,
        'sys:manage', 'system', '1', 'C', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1774989171070132225, 1774988797961625601, '', '2024-04-02 10:36:10.746', '2024-08-07 22:25:06.480755',
        '用户管理', '', 1, 'sys:user:page', 'system/user', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1774989299571023873, 1774988797961625601, '', '2024-04-02 10:36:41.381', '2024-08-07 22:25:16.925851',
        '角色管理', '', 2, 'sys:role:page', 'system/role', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1774989413723201537, 1774988797961625601, '', '2024-04-02 10:37:08.598', '2024-08-07 22:25:28.793023',
        '菜单管理', '', 3, 'sys:menu:list', 'system/menu', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1774989613409820673, 1774988797961625601, '', '2024-04-02 10:37:56.207', '2024-08-07 23:01:55.174129',
        '字典管理', '', 7, 'sys:dic:type:page', 'system/dic-type', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021541133049858, 1774988797961625601, NULL, '2024-05-30 11:31:18.531', '2024-08-07 23:02:37.02201',
        '参数管理', NULL, 5, 'sys:param:page', 'system/param', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796022172430327809, 1774988797961625601, NULL, '2024-05-30 11:33:49.044', '2024-08-07 23:02:49.865975',
        '通知管理', NULL, 8, 'sys:notice:page', 'system/notice', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021232914620418, 1796021009022672898, NULL, '2024-05-30 11:30:05.046', '2024-08-07 23:03:14.22632',
        '操作日志', NULL, 102, 'sys:operation:log:page', 'system/operation-log', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021139125788674, 1796021009022672898, NULL, '2024-05-30 11:29:42.684', '2024-08-07 23:03:25.293062',
        '登录日志', NULL, 101, 'sys:login:log:page', 'system/login-log', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796060953715892226, 1774988797961625601, NULL, '2024-05-30 14:07:55.222', '2024-08-07 23:03:49.77572',
        '地区管理', NULL, 6, 'sys:area:get', 'system/area', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796061831537582081, 0, NULL, '2024-05-30 14:11:24.512', '2024-08-07 23:26:26.547', '工作台', NULL, 1, 'list',
        'dashboard/workplace', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182397931829018624, 1796097853411463169, NULL, '2024-08-17 20:45:15.739697', '2024-09-17 12:08:13.4328',
        '定时任务执行记录', NULL, 51, 'sys:job:record:page', 'system/job-record', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796021009022672898, 1774988797961625601, NULL, '2024-05-30 11:29:11.665', '2024-08-17 20:48:38.970784',
        '系统日志', NULL, 100, 'sys:log', 'log', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399131471265792, 182399024508125184, NULL, '2024-08-17 20:50:01.755118', '2024-08-17 20:50:01.755118',
        '新增', NULL, 1, 'sys:rate:limit:add', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399229668311040, 182399024508125184, NULL, '2024-08-17 20:50:25.168745', '2024-08-17 20:50:25.168745',
        '删除', NULL, 20, 'sys:rate:limit:del', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399321674563584, 182399024508125184, NULL, '2024-08-17 20:50:47.105003', '2024-08-17 20:50:47.105003',
        '修改', NULL, 30, 'sys:rate:limit:update', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399791403057152, 182399662096859136, NULL, '2024-08-17 20:52:39.09624', '2024-08-17 20:52:39.09624', '新增',
        NULL, 1, 'sys:sentinel:add', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399393929838592, 182399024508125184, NULL, '2024-08-17 20:51:04.332149', '2024-08-17 20:54:35.522523',
        '详情', NULL, 40, 'sys:rate:limit:get', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796085420441690114, 1774988797961625601, NULL, '2024-05-30 15:45:08.547', '2024-09-16 21:48:10.458924',
        '岗位管理', NULL, 9, 'sys:post:page', 'system/post', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182397707983208448, 1796097853411463169, NULL, '2024-08-17 20:44:22.371618', '2024-09-17 12:07:54.949814',
        '定时任务监控', NULL, 41, 'sys:job:page', 'system/job', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182398138507542528, 182397707983208448, NULL, '2024-08-17 20:46:05.015256', '2024-09-18 09:49:36.09008',
        '状态修改', NULL, 20, 'sys:job:changeStatus', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399662096859136, 1774988797961625601, NULL, '2024-08-17 20:52:08.266511', '2024-09-16 23:54:35.789193',
        '热点及熔断配置', NULL, 30, 'sys:sentinel:page', 'system/sentinel', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399865734512640, 182399662096859136, NULL, '2024-08-17 20:52:56.818491', '2024-08-17 20:52:56.818491',
        '删除', NULL, 20, 'sys:sentinel:del', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182398573234569216, 1796097853411463169, NULL, '2024-08-17 20:47:48.662945', '2025-04-05 21:48:44.77441',
        '客户端 SQL监控', NULL, 35, 'sys:db:api', NULL, '1', 'M', '1', '1',
        '/apis2/druid/index.html');
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399965839966208, 182399662096859136, NULL, '2024-08-17 20:53:20.692253', '2024-08-17 20:53:20.692253',
        '修改', NULL, 30, 'sys:sentinel:update', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182400045523353600, 182399662096859136, NULL, '2024-08-17 20:53:39.684645', '2024-08-17 20:53:39.684645',
        '详情', NULL, 40, 'sys:sentinel:get', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182400113949229056, 182399662096859136, NULL, '2024-08-17 20:53:55.997199', '2024-08-17 20:53:55.997199',
        '刷新', NULL, 50, 'sys:sentinel:refresh', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399460417945600, 182399024508125184, NULL, '2024-08-17 20:51:20.182756', '2024-08-17 20:54:24.08964', '刷新',
        NULL, 50, 'sys:rate:limit:refresh', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (182399024508125184, 1774988797961625601, NULL, '2024-08-17 20:49:36.253089', '2024-09-16 20:07:59.226409',
        '流控配置', NULL, 20, 'sys:rate:limit:page', 'system/rate-limit', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (193823321902505984, 182397707983208448, '手动执行一次定时任务', '2024-09-18 09:25:41.007838',
        '2024-10-28 22:40:46.444166', '手动执行', NULL, 1, 'sys:job:start', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (217157734232981504, 217157240978636800, NULL, '2024-11-21 18:48:18.436982', '2024-11-21 18:48:18.436982',
        '封禁30分钟', NULL, 20, 'sys:disable:user', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (217157851363115008, 217157240978636800, NULL, '2024-11-21 18:48:46.363307', '2024-11-21 18:48:46.363307',
        '封禁指定时间', NULL, 30, 'sys:disable:user:time', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (217157611050467328, 217157240978636800, NULL, '2024-11-21 18:47:49.069356', '2024-11-22 10:00:31.177301',
        '踢下线', NULL, 10, 'sys:kickout:user', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (217157240978636800, 1796097853411463169, NULL, '2024-11-21 18:46:20.838902', '2024-11-23 10:58:09.953313',
        '在线用户', NULL, 30, 'sys:online:user:page', 'system/online-user', '1', 'M', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (224987027503788032, 1774989171070132225, NULL, '2024-12-13 09:19:07.415826', '2024-12-13 09:19:07.415826',
        '用户解封', NULL, 70, 'sys:undisable:user', NULL, '1', 'B', '0', '1', NULL);
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (1796098021477224450, 1796097853411463169, NULL, '2024-05-30 16:35:12.866', '2025-04-05 21:48:30.054814',
        '服务监控', NULL, 31, 'sys:monitor:service', '', '1', 'M', '1', '1',
        '/monitor/wallboard');
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (197182760814596096, 1796097853411463169, NULL, '2024-09-27 15:54:53.658433', '2025-04-05 21:48:50.555553',
        '服务端 SQL监控', NULL, 37, 'sys:db:admin', NULL, '1', 'M', '1', '1',
        '/apis/druid/index.html');
INSERT INTO "sys_menu" ("id", "p_id", "remark", "create_time", "update_time", "menu_name", "pic", "first_sort",
                        "permission_mark", "module_path", "dic_status", "dic_type", "dic_outer", "dic_show",
                        "outer_url")
VALUES (194755127854211072, 1796097853411463169, NULL, '2024-09-20 23:08:20.856075', '2025-04-05 21:49:11.41707',
        '后台接口文档', NULL, 70, 'sys:admin:api', '', '1', 'M', '1', '1',
        '/apis/doc.html#/home');



CREATE TABLE "sys_notice"
(
    "id"             int8                                        NOT NULL,
    "remark"         varchar(255) COLLATE "pg_catalog"."default",
    "create_time"    timestamp(6)                                NOT NULL,
    "update_time"    timestamp(6)                                NOT NULL,
    "title"          varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
    "dic_notice"     varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "dic_status"     varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "notice_content" varchar(900) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "sys_notice"."id" IS 'id';
COMMENT ON COLUMN "sys_notice"."remark" IS '备注';
COMMENT ON COLUMN "sys_notice"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_notice"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_notice"."title" IS '标题';
COMMENT ON COLUMN "sys_notice"."dic_notice" IS '公告类型';
COMMENT ON COLUMN "sys_notice"."dic_status" IS '状态';
COMMENT ON COLUMN "sys_notice"."notice_content" IS '内容';
COMMENT ON TABLE "sys_notice" IS '系统公告表';


CREATE TABLE "sys_operation_log"
(
    "id"                  int8                                        NOT NULL,
    "remark"              varchar(255) COLLATE "pg_catalog"."default",
    "create_time"         timestamp(6)                                NOT NULL,
    "module_name"         varchar(128) COLLATE "pg_catalog"."default",
    "request_uri"         varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
    "request_method"      varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "op_method"           varchar(255) COLLATE "pg_catalog"."default",
    "request_param"       text COLLATE "pg_catalog"."default",
    "resp_value"          text COLLATE "pg_catalog"."default",
    "resp_status"         varchar(32) COLLATE "pg_catalog"."default",
    "time_consuming"      int8                                        NOT NULL,
    "ip"                  varchar(64) COLLATE "pg_catalog"."default",
    "operation_type"      varchar(64) COLLATE "pg_catalog"."default",
    "operation_user_name" varchar(64) COLLATE "pg_catalog"."default",
    "operation_user_id"   int8                                        NOT NULL
)
;
COMMENT ON COLUMN "sys_operation_log"."id" IS 'id';
COMMENT ON COLUMN "sys_operation_log"."remark" IS '备注';
COMMENT ON COLUMN "sys_operation_log"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_operation_log"."module_name" IS '操作模块';
COMMENT ON COLUMN "sys_operation_log"."request_uri" IS '请求地址';
COMMENT ON COLUMN "sys_operation_log"."request_method" IS '请求方式';
COMMENT ON COLUMN "sys_operation_log"."op_method" IS '操作方法';
COMMENT ON COLUMN "sys_operation_log"."request_param" IS '请求参数';
COMMENT ON COLUMN "sys_operation_log"."resp_value" IS '返回参数';
COMMENT ON COLUMN "sys_operation_log"."resp_status" IS '操作状态';
COMMENT ON COLUMN "sys_operation_log"."time_consuming" IS '消耗时间';
COMMENT ON COLUMN "sys_operation_log"."ip" IS '操作地址';
COMMENT ON COLUMN "sys_operation_log"."operation_type" IS '操作类型';
COMMENT ON COLUMN "sys_operation_log"."operation_user_name" IS '操作人';
COMMENT ON COLUMN "sys_operation_log"."operation_user_id" IS '操作人id';
COMMENT ON TABLE "sys_operation_log" IS '操作日志';


CREATE TABLE "sys_param"
(
    "id"          int8                                         NOT NULL,
    "remark"      varchar(255) COLLATE "pg_catalog"."default",
    "create_time" timestamp(6)                                 NOT NULL,
    "update_time" timestamp(6)                                 NOT NULL,
    "param_name"  varchar(32) COLLATE "pg_catalog"."default"   NOT NULL,
    "param_key"   varchar(32) COLLATE "pg_catalog"."default"   NOT NULL,
    "param_value" varchar(4096) COLLATE "pg_catalog"."default" NOT NULL,
    "extra1"      varchar(512) COLLATE "pg_catalog"."default",
    "extra2"      varchar(512) COLLATE "pg_catalog"."default",
    "extra3"      varchar(512) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_param"."id" IS 'id';
COMMENT ON COLUMN "sys_param"."remark" IS '备注';
COMMENT ON COLUMN "sys_param"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_param"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_param"."param_name" IS '参数友好名';
COMMENT ON COLUMN "sys_param"."param_key" IS '参数键名';
COMMENT ON COLUMN "sys_param"."param_value" IS '参数值';
COMMENT ON COLUMN "sys_param"."extra1" IS '扩展字段1';
COMMENT ON COLUMN "sys_param"."extra2" IS '扩展字段2';
COMMENT ON COLUMN "sys_param"."extra3" IS '扩展字段3';
COMMENT ON TABLE "sys_param" IS '参数配置表';



INSERT INTO "sys_param" ("id", "remark", "create_time", "update_time", "param_name", "param_key", "param_value",
                         "extra1", "extra2", "extra3")
VALUES (220823398730641408, '密码长度是10位以上必须包含大写、小写、数字和特殊字符，不能包含用户名、连续字符，请修改',
        '2024-12-01 21:34:20.958972',
        '2025-06-17 09:26:14.579784', '后台用户密码强度校验', 'admin_user_password',
        '^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{10,}$', NULL, NULL, NULL);
INSERT INTO "sys_param" ("id", "remark", "create_time", "update_time", "param_name", "param_key", "param_value",
                         "extra1", "extra2", "extra3")
VALUES (292393741077975040, '密码长度是10位以上必须包含大写、小写、数字和特殊字符，不能包含用户名、连续字符，请修改',
        '2025-06-17 09:29:20.291135',
        '2025-06-17 09:29:20.291135', '密码规则校验', 'admin_not_match_password',
        '^(?!.*(?:{}|123456|admin|test|qweasd|qwezxc|147258|13579))(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[\w@$!%*?&]{10,}$',
        NULL, NULL, NULL);
INSERT INTO "sys_param" ("id", "remark", "create_time", "update_time", "param_name", "param_key", "param_value",
                         "extra1", "extra2", "extra3")
VALUES (292396861388492800, '密码连续输错若干次将锁定账户', '2025-06-17 09:41:44.229511', '2025-06-17 09:41:44.229511',
        '密码错误次数校验', 'admin_password_error_count', '5', '30', NULL, NULL);



CREATE TABLE "sys_post"
(
    "id"          int8                                       NOT NULL,
    "remark"      varchar(255) COLLATE "pg_catalog"."default",
    "create_time" timestamp(6)                               NOT NULL,
    "update_time" timestamp(6)                               NOT NULL,
    "post_name"   varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "code"        varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "first_sort"  int4 DEFAULT 1,
    "dic_status"  varchar(32) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "sys_post"."id" IS 'id';
COMMENT ON COLUMN "sys_post"."remark" IS '备注';
COMMENT ON COLUMN "sys_post"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_post"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_post"."post_name" IS '岗位名称';
COMMENT ON COLUMN "sys_post"."code" IS '岗位编码';
COMMENT ON COLUMN "sys_post"."first_sort" IS '岗位排序';
COMMENT ON COLUMN "sys_post"."dic_status" IS '状态字段value';
COMMENT ON TABLE "sys_post" IS '岗位信息表';


CREATE TABLE "sys_rate_limit_rule"
(
    "id"                   int8                                       NOT NULL,
    "create_time"          timestamp(6)                               NOT NULL,
    "update_time"          timestamp(6)                               NOT NULL,
    "api_uri"              varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
    "limit_for_period"     int4                                       NOT NULL,
    "limit_refresh_period" int4                                       NOT NULL,
    "dic_status"           varchar(32) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '1'::character varying,
    "dic_limit"            varchar(32) COLLATE "pg_catalog"."default"          DEFAULT '1'::character varying,
    "message"              varchar(255) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_rate_limit_rule"."id" IS 'id';
COMMENT ON COLUMN "sys_rate_limit_rule"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_rate_limit_rule"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_rate_limit_rule"."api_uri" IS '限流交易接口路径';
COMMENT ON COLUMN "sys_rate_limit_rule"."limit_for_period" IS '限流次数';
COMMENT ON COLUMN "sys_rate_limit_rule"."limit_refresh_period" IS '限流时间秒';
COMMENT ON COLUMN "sys_rate_limit_rule"."dic_status" IS '状态字段key';
COMMENT ON COLUMN "sys_rate_limit_rule"."dic_limit" IS '流控字段key，1单机，2全局';
COMMENT ON COLUMN "sys_rate_limit_rule"."message" IS '流控提示语';
COMMENT ON TABLE "sys_rate_limit_rule" IS '限流规则表';


CREATE TABLE "sys_role"
(
    "id"          int8                                       NOT NULL,
    "role_name"   varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "mark"        varchar(32) COLLATE "pg_catalog"."default" DEFAULT 'common'::character varying,
    "first_sort"  int4                                       DEFAULT 1,
    "dic_status"  varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
    "remark"      varchar(255) COLLATE "pg_catalog"."default",
    "create_time" timestamp(6)                               NOT NULL,
    "update_time" timestamp(6)                               NOT NULL
)
;
COMMENT ON COLUMN "sys_role"."id" IS 'id';
COMMENT ON COLUMN "sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "sys_role"."mark" IS '权限字符标识（common，admin）';
COMMENT ON COLUMN "sys_role"."first_sort" IS '排序';
COMMENT ON COLUMN "sys_role"."dic_status" IS '状态字段value';
COMMENT ON COLUMN "sys_role"."remark" IS '备注';
COMMENT ON COLUMN "sys_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_role"."update_time" IS '更新时间';
COMMENT ON TABLE "sys_role" IS '系统角色';



INSERT INTO "sys_role" ("id", "role_name", "mark", "first_sort", "dic_status", "remark", "create_time", "update_time")
VALUES (1, '超管', 'admin', 1, '1', 'IBoot', '2024-04-01 10:00:19', '2024-09-20 22:47:19.85874');
INSERT INTO "sys_role" ("id", "role_name", "mark", "first_sort", "dic_status", "remark", "create_time", "update_time")
VALUES (2, '管理员', 'common', 2, '1', 'common', '2024-04-01 10:01:05', '2024-12-28 20:19:40.296419');



CREATE TABLE "sys_role_menu"
(
    "id"      int8 NOT NULL,
    "role_id" int8 NOT NULL,
    "menu_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "sys_role_menu"."id" IS 'id';
COMMENT ON COLUMN "sys_role_menu"."role_id" IS '角色id';
COMMENT ON COLUMN "sys_role_menu"."menu_id" IS '菜单id';
COMMENT ON TABLE "sys_role_menu" IS '系统角色菜单管理表';


INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842196504576, 1, 1796061831537582081);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842213281792, 1, 1774988797961625601);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842217476096, 1, 1774989413723201537);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842217476097, 1, 1795991922514288642);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842217476098, 1, 1795990490100752385);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842221670400, 1, 1795990833442283521);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842221670401, 1, 1795992072091557890);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842221670402, 1, 1774989171070132225);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842221670403, 1, 1795992808292573186);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842225864704, 1, 1795992924915195905);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842225864705, 1, 1795993084961447937);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842225864706, 1, 1795993197796614145);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842230059008, 1, 1795993317200060418);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842230059009, 1, 1795993520246317057);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842230059010, 1, 1796021541133049858);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842230059011, 1, 1796021614621450242);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842234253312, 1, 1796021678756552705);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842234253313, 1, 1796021741490757633);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842234253314, 1, 1796021805789437953);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842242641920, 1, 1774989613409820673);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842242641921, 1, 1795995873171169282);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842242641922, 1, 1796020451943604225);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842242641923, 1, 1795995788874047489);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842246836224, 1, 1796020147999170561);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842246836225, 1, 1796022172430327809);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842246836226, 1, 1796059706652844033);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842246836227, 1, 1796059876866088961);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842251030528, 1, 1796059796327063553);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842251030529, 1, 1796059961490366466);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842251030530, 1, 1796021009022672898);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842251030531, 1, 1796021232914620418);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842255224832, 1, 1796021299180429314);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842255224833, 1, 1796021139125788674);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842255224834, 1, 1774989299571023873);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842255224835, 1, 1795994302542733313);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842259419136, 1, 1795993652924735489);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842259419137, 1, 1795994170308911106);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842259419138, 1, 1795994473108299777);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842263613440, 1, 1795994849459003394);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842263613441, 1, 1796060128213950466);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842263613442, 1, 1796060194748194818);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842267807744, 1, 1796060260783316993);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842267807745, 1, 1796060334884085762);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842267807746, 1, 1796060416408772609);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842272002048, 1, 1796060953715892226);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842272002049, 1, 1796061012297736193);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842272002050, 1, 1796061148277071874);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842276196352, 1, 1796061083537989634);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842276196353, 1, 1796085528562458626);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842276196354, 1, 1796085598330511361);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842276196355, 1, 1796085670606757889);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842280390656, 1, 1796085769583943681);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842280390657, 1, 1796097853411463169);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842280390658, 1, 1796098021477224450);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842280390659, 1, 1796094414543556609);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842284584960, 1, 1796085420441690114);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842284584961, 1, 182399024508125184);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842284584962, 1, 182399131471265792);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842284584963, 1, 182399229668311040);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842288779264, 1, 182399321674563584);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842288779265, 1, 182399393929838592);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842288779266, 1, 182399460417945600);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842288779267, 1, 182399662096859136);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842292973568, 1, 182399791403057152);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842292973569, 1, 182399865734512640);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842292973570, 1, 182399965839966208);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842292973571, 1, 182400045523353600);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842297167872, 1, 182400113949229056);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842297167873, 1, 182398573234569216);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842297167874, 1, 182397707983208448);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842297167875, 1, 182398138507542528);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842301362176, 1, 182397931829018624);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (194749842301362177, 1, 193823321902505984);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080552845312, 2, 1796021009022672898);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080557039616, 2, 1796021139125788674);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080561233920, 2, 1796021232914620418);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080565428224, 2, 1796021299180429314);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080569622528, 2, 1774989171070132225);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080569622529, 2, 1795992808292573186);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080569622530, 2, 1795992924915195905);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080573816832, 2, 1795993084961447937);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080573816833, 2, 1795993197796614145);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080573816834, 2, 1795993317200060418);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080573816835, 2, 1795993520246317057);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080582205440, 2, 1796022172430327809);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080582205441, 2, 1796059706652844033);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080582205442, 2, 1796059876866088961);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080582205443, 2, 1796059796327063553);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080590594048, 2, 1796059961490366466);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080590594049, 2, 1774989299571023873);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080590594050, 2, 1795994473108299777);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080590594051, 2, 1796060953715892226);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080594788352, 2, 1796061012297736193);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080594788353, 2, 1796061148277071874);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080594788354, 2, 1796061083537989634);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080594788355, 2, 1796085420441690114);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080594788356, 2, 1796085528562458626);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080598982656, 2, 1796085598330511361);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080598982657, 2, 1796085670606757889);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080598982658, 2, 1796061831537582081);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080598982659, 2, 1774988797961625601);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080598982660, 2, 1796085769583943681);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080603176960, 2, 1796097853411463169);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080603176961, 2, 1796098021477224450);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080603176962, 2, 182398573234569216);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080603176963, 2, 197182760814596096);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080603176964, 2, 182397707983208448);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080607371264, 2, 193823321902505984);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080607371265, 2, 182398138507542528);
INSERT INTO "sys_role_menu" ("id", "role_id", "menu_id")
VALUES (230589080611565568, 2, 182397931829018624);


CREATE TABLE "sys_sentinel_rule"
(
    "id"              int8                                        NOT NULL,
    "create_time"     timestamp(6)                                NOT NULL,
    "update_time"     timestamp(6)                                NOT NULL,
    "api_uri"         varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
    "grade"           int2                                        NOT NULL DEFAULT 1,
    "count"           int4                                        NOT NULL DEFAULT 10,
    "duration_in_sec" int4                                        NOT NULL DEFAULT 1,
    "dic_status"      varchar(32) COLLATE "pg_catalog"."default"           DEFAULT '1'::character varying,
    "message"         varchar(255) COLLATE "pg_catalog"."default",
    "dic_type"        varchar(32) COLLATE "pg_catalog"."default"           DEFAULT 'HOT'::character varying,
    "use_login_token" int2                                                 DEFAULT 0
)
;
COMMENT ON COLUMN "sys_sentinel_rule"."id" IS 'id';
COMMENT ON COLUMN "sys_sentinel_rule"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_sentinel_rule"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_sentinel_rule"."api_uri" IS '资源名称';
COMMENT ON COLUMN "sys_sentinel_rule"."grade" IS '1QPS,0Thread';
COMMENT ON COLUMN "sys_sentinel_rule"."count" IS '次数';
COMMENT ON COLUMN "sys_sentinel_rule"."duration_in_sec" IS '时长';
COMMENT ON COLUMN "sys_sentinel_rule"."dic_status" IS '状态字段key';
COMMENT ON COLUMN "sys_sentinel_rule"."message" IS '提示语';
COMMENT ON COLUMN "sys_sentinel_rule"."dic_type" IS 'HOT：热点缓存,OUT：第三方熔断';
COMMENT ON COLUMN "sys_sentinel_rule"."use_login_token" IS 'HOT缓存才需要此字段，默认为0false，1是true缓存需要区分用户';


CREATE TABLE "sys_user"
(
    "id"              int8                                        NOT NULL,
    "user_name"       varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "create_time"     timestamp(6)                                NOT NULL,
    "update_time"     timestamp(6)                                NOT NULL,
    "user_nick_name"  varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "department_id"   int8                                        NOT NULL,
    "department_name" varchar(64) COLLATE "pg_catalog"."default"  NOT NULL,
    "phone_num"       varchar(11) COLLATE "pg_catalog"."default"  NOT NULL,
    "dic_status"      varchar(32) COLLATE "pg_catalog"."default"  NOT NULL,
    "psd"             varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
    "remark"          varchar(255) COLLATE "pg_catalog"."default",
    "last_login_time" timestamp(6),
    "ip"              varchar(64) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_user"."id" IS 'id';
COMMENT ON COLUMN "sys_user"."user_name" IS '用户名';
COMMENT ON COLUMN "sys_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_user"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_user"."user_nick_name" IS '用户昵称';
COMMENT ON COLUMN "sys_user"."department_id" IS '部门id';
COMMENT ON COLUMN "sys_user"."department_name" IS '部门名称';
COMMENT ON COLUMN "sys_user"."phone_num" IS '手机号码';
COMMENT ON COLUMN "sys_user"."dic_status" IS '状态字段value';
COMMENT ON COLUMN "sys_user"."psd" IS '密码';
COMMENT ON COLUMN "sys_user"."remark" IS '备注';
COMMENT ON COLUMN "sys_user"."last_login_time" IS '最后登录时间';
COMMENT ON COLUMN "sys_user"."ip" IS '最后登录ip';
COMMENT ON TABLE "sys_user" IS '系统用户';



INSERT INTO "sys_user" ("id", "user_name", "create_time", "update_time", "user_nick_name", "department_id",
                        "department_name", "phone_num", "dic_status", "psd", "remark", "last_login_time", "ip")
VALUES (1796084901891497986, 'admin', '2024-05-30 15:43:04.911', '2025-06-17 10:40:08.389805', 'admin',
        1793456890960596993, 'GD', '13566666666', '0', '!', NULL,
        '2025-06-17 10:40:08.387', '127.0.0.1');
INSERT INTO "sys_user" ("id", "user_name", "create_time", "update_time", "user_nick_name", "department_id",
                        "department_name", "phone_num", "dic_status", "psd", "remark", "last_login_time", "ip")
VALUES (1, 'iboot', '2024-03-31 23:07:20', '2025-12-03 10:11:04.002427', '超级IBoot', 1, 'IBoot', '13188888888', '1',
        '!', '超级管理员', '2025-12-03 10:11:03.991', '');



CREATE TABLE "sys_user_role"
(
    "id"      int8 NOT NULL,
    "role_id" int8 NOT NULL,
    "user_id" int8 NOT NULL
)
;
COMMENT ON COLUMN "sys_user_role"."id" IS 'id';
COMMENT ON COLUMN "sys_user_role"."role_id" IS '角色id';
COMMENT ON COLUMN "sys_user_role"."user_id" IS '用户id';
COMMENT ON TABLE "sys_user_role" IS '系统用户角色关联表';



INSERT INTO "sys_user_role" ("id", "role_id", "user_id")
VALUES (1795756535221002241, 1, 1);
INSERT INTO "sys_user_role" ("id", "role_id", "user_id")
VALUES (1796084901908275201, 2, 1796084901891497986);



ALTER TABLE "area_tree"
    ADD CONSTRAINT "area_tree_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_data_scope_rule"
    ADD CONSTRAINT "sys_data_scope_rule_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_department"
    ADD CONSTRAINT "sys_department_pkey" PRIMARY KEY ("id");

CREATE UNIQUE INDEX "idx_dic_data_code_value" ON "sys_dic_data" USING btree (
                                                                             "dic_value" COLLATE "pg_catalog"."default"
                                                                             "pg_catalog"."text_ops" ASC NULLS LAST,
                                                                             "dic_type_code"
                                                                             COLLATE "pg_catalog"."default"
                                                                             "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_dic_data"
    ADD CONSTRAINT "sys_dic_data_pkey" PRIMARY KEY ("id");


CREATE UNIQUE INDEX "idx_dic_type_code" ON "sys_dic_type" USING btree (
                                                                       "code" COLLATE "pg_catalog"."default"
                                                                       "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_dic_type"
    ADD CONSTRAINT "sys_dic_type_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_file_detail"
    ADD CONSTRAINT "sys_file_detail_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_file_part_detail"
    ADD CONSTRAINT "sys_file_part_detail_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_job"
    ADD CONSTRAINT "sys_job_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_job_record"
    ADD CONSTRAINT "sys_job_record_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_login_log"
    ADD CONSTRAINT "sys_login_log_pkey" PRIMARY KEY ("id");

ALTER TABLE "sys_menu"
    ADD CONSTRAINT "sys_menu_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_notice"
    ADD CONSTRAINT "sys_notice_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_operation_log"
    ADD CONSTRAINT "sys_operation_log_pkey" PRIMARY KEY ("id");


CREATE UNIQUE INDEX "idx_param_key" ON "sys_param" USING btree (
                                                                "param_key" COLLATE "pg_catalog"."default"
                                                                "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_param"
    ADD CONSTRAINT "sys_param_pkey" PRIMARY KEY ("id");


CREATE UNIQUE INDEX "idx_post_code" ON "sys_post" USING btree (
                                                               "code" COLLATE "pg_catalog"."default"
                                                               "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_post"
    ADD CONSTRAINT "sys_post_pkey" PRIMARY KEY ("id");


CREATE UNIQUE INDEX "api_uri_index" ON "sys_rate_limit_rule" USING btree (
                                                                          "api_uri" COLLATE "pg_catalog"."default"
                                                                          "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_rate_limit_rule"
    ADD CONSTRAINT "sys_rate_limit_rule_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_role"
    ADD CONSTRAINT "sys_role_pkey" PRIMARY KEY ("id");

CREATE UNIQUE INDEX "idx_role_name" ON "sys_role" USING btree (
                                                              "role_name" COLLATE "pg_catalog"."default"
                                                              "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_role_menu"
    ADD CONSTRAINT "sys_role_menu_pkey" PRIMARY KEY ("id");

CREATE UNIQUE INDEX "idx_role_menu_relation" ON "sys_role_menu" USING btree (
                                                                            "role_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
                                                                            "menu_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

ALTER TABLE "sys_sentinel_rule"
    ADD CONSTRAINT "sys_sentinel_rule_pkey" PRIMARY KEY ("id");


CREATE UNIQUE INDEX "idx_user_name" ON "sys_user" USING btree (
                                                               "user_name" COLLATE "pg_catalog"."default"
                                                               "pg_catalog"."text_ops" ASC NULLS LAST
    );


ALTER TABLE "sys_user"
    ADD CONSTRAINT "sys_user_pkey" PRIMARY KEY ("id");


ALTER TABLE "sys_user_role"
    ADD CONSTRAINT "sys_user_role_pkey" PRIMARY KEY ("id");

CREATE UNIQUE INDEX "idx_user_role_relation" ON "sys_user_role" USING btree (
                                                                            "user_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
                                                                            "role_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

CREATE TABLE "sys_ai_chat_his_message"
(
    "id"              int8         NOT NULL,
    "create_time"     timestamp(6) NOT NULL,
    "update_time"     timestamp(6) NOT NULL,
    "is_deleted"      int8         NOT NULL,
    "conversation_id" varchar(64) COLLATE "pg_catalog"."default",
    "message_type"    varchar(32) COLLATE "pg_catalog"."default",
    "content"         text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "sys_ai_chat_his_message"."id" IS 'id';
COMMENT ON COLUMN "sys_ai_chat_his_message"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_ai_chat_his_message"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_ai_chat_his_message"."is_deleted" IS '是否删除';
COMMENT ON COLUMN "sys_ai_chat_his_message"."conversation_id" IS '会话ID';
COMMENT ON COLUMN "sys_ai_chat_his_message"."message_type" IS '消息类型';
COMMENT ON COLUMN "sys_ai_chat_his_message"."content" IS '消息内容';
COMMENT ON TABLE "sys_ai_chat_his_message" IS 'AI对话历史表';

CREATE INDEX "idx_conversation_id_create_time" ON "sys_ai_chat_his_message" USING btree (
                                                                                         "conversation_id"
                                                                                         COLLATE "pg_catalog"."default"
                                                                                         "pg_catalog"."text_ops"
                                                                                         ASC NULLS LAST,
                                                                                         "create_time"
                                                                                         "pg_catalog"."timestamp_ops"
                                                                                         ASC NULLS LAST,
                                                                                         "is_deleted"
                                                                                         "pg_catalog"."int8_ops"
                                                                                         ASC NULLS LAST
    );

ALTER TABLE "sys_ai_chat_his_message"
    ADD CONSTRAINT "sys_ai_chat_his_message_pkey" PRIMARY KEY ("id");
