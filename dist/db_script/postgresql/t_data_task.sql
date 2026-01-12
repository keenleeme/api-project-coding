-- ----------------------------
-- 数据维护任务表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_task"
(
    "data_task_id"          int8                                NOT NULL,
    "data_task_type"        text COLLATE "pg_catalog"."default" NOT NULL,
    "data_partition_id"     int8                                NOT NULL,
    "data_partition_date"   date                                NOT NULL,
    "data_task_priority"    int4                                NOT NULL DEFAULT 0,
    "data_task_retry_times" int4                                NOT NULL DEFAULT 0,
    "data_task_status"      text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unprocessed'::text,
    "data_task_status_desc" text COLLATE "pg_catalog"."default",
    "data_task_source"      text COLLATE "pg_catalog"."default" NOT NULL,
    "data_task_parent_id"   int8                                         DEFAULT 0,
    "data_task_param"       text COLLATE "pg_catalog"."default",
    "data_task_start_time"  timestamp(6),
    "data_task_end_time"    timestamp(6),
    "data_task_log"         text COLLATE "pg_catalog"."default",
    "create_time"           timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"           timestamp(6),
    "deleted"               int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_task_pkey" PRIMARY KEY ("data_task_id")
    )
;

ALTER TABLE "public"."t_data_task"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_data_partition_id" ON "public"."t_data_task" USING btree (
    "data_partition_id"
    "pg_catalog"."int8_ops" ASC
    NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_data_task_status" ON "public"."t_data_task" USING btree (
    "data_task_status"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops" ASC
    NULLS LAST
    );

COMMENT ON COLUMN "public"."t_data_task"."data_task_id" IS '数据维护任务ID';

COMMENT ON COLUMN "public"."t_data_task"."data_task_type" IS '数据维护任务类型：backup数据备份、localRestore从本地还原、upload上传、remoteRestore从远程还原、onlineCleanup清理在线数据、backupCleanup清理备份数据';

COMMENT ON COLUMN "public"."t_data_task"."data_partition_id" IS '数据维护的分区ID';

COMMENT ON COLUMN "public"."t_data_task"."data_partition_date" IS '数据维护的分区日期';

COMMENT ON COLUMN "public"."t_data_task"."data_task_priority" IS '数据维护任务优先级，数字越大越优先';

COMMENT ON COLUMN "public"."t_data_task"."data_task_retry_times" IS '数据维护任务重试次数';

COMMENT ON COLUMN "public"."t_data_task"."data_task_status" IS '数据维护任务状态：unprocessed未执行，processing执行中，success执行成功，failed执行失败，skip自动跳过';

COMMENT ON COLUMN "public"."t_data_task"."data_task_status_desc" IS '数据维护任务状态描述';

COMMENT ON COLUMN "public"."t_data_task"."data_task_source" IS '数据维护任务来源：user用户触发，auto自动触发';

COMMENT ON COLUMN "public"."t_data_task"."data_task_parent_id" IS '数据维护任务的父级任务ID';

COMMENT ON COLUMN "public"."t_data_task"."data_task_param" IS '数据维护任务内部参数';

COMMENT ON COLUMN "public"."t_data_task"."data_task_start_time" IS '数据维护任务执行开始时间';

COMMENT ON COLUMN "public"."t_data_task"."data_task_end_time" IS '数据维护任务执行结束时间';

COMMENT ON COLUMN "public"."t_data_task"."data_task_log" IS '数据维护任务执行的日志信息';

COMMENT ON COLUMN "public"."t_data_task"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_task"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_task"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_data_task" IS '数据维护任务';

COMMENT ON INDEX "public"."idx_data_partition_id" IS '数据分区ID查询索引';

COMMENT ON INDEX "public"."idx_data_task_status" IS '数据维护任务状态查询索引';
-- ----------------------------
-- 数据维护任务表结束
-- ----------------------------
