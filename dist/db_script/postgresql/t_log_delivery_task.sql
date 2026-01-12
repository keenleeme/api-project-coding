-- ----------------------------
-- 日志外送任务配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_log_delivery_task"
(
    "log_delivery_task_id"      int8                                NOT NULL,
    "log_delivery_task_name"    text COLLATE "pg_catalog"."default" NOT NULL,
    "log_delivery_inf_id"       int8                                NOT NULL,
    "log_delivery_log_type"     text COLLATE "pg_catalog"."default",
    "log_delivery_match_config" jsonb,
    "create_time"               timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"               timestamp(6),
    "deleted"                   int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_log_delivery_task_pkey" PRIMARY KEY ("log_delivery_task_id"),
    CONSTRAINT "uk_log_send_task_name" UNIQUE ("log_delivery_task_name")
    )
;

ALTER TABLE "public"."t_log_delivery_task"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_log_delivery_inf_id" ON "public"."t_log_delivery_task" USING btree (
    "log_delivery_inf_id"
    "pg_catalog"."int8_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_log_delivery_task"."log_delivery_task_id" IS '日志外送任务主键ID';

COMMENT ON COLUMN "public"."t_log_delivery_task"."log_delivery_task_name" IS '日志外送任务名称';

COMMENT ON COLUMN "public"."t_log_delivery_task"."log_delivery_inf_id" IS '日志外送接口ID';

COMMENT ON COLUMN "public"."t_log_delivery_task"."log_delivery_log_type" IS '日志外送的日志类型：audit审计日志，alarm告警日志，多个日志类型用逗号分隔';

COMMENT ON COLUMN "public"."t_log_delivery_task"."log_delivery_match_config" IS '日志外送任务匹配条件：json对象key值：protoApp应用层协议';

COMMENT ON COLUMN "public"."t_log_delivery_task"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_log_delivery_task"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_log_delivery_task"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_log_send_task_name" ON "public"."t_log_delivery_task" IS '日志外送任务名称唯一键';

COMMENT ON TABLE "public"."t_log_delivery_task" IS '日志外送任务';

COMMENT ON INDEX "public"."idx_log_delivery_inf_id" IS '日志外送接口ID索引';
-- ----------------------------
-- 日志外送任务配置表结束
-- ----------------------------
