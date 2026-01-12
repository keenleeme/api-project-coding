
-- ----------------------------
-- 日志外送接口配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_log_delivery_inf"
(
    "log_delivery_inf_id"         int8                                NOT NULL,
    "log_delivery_inf_name"       text COLLATE "pg_catalog"."default" NOT NULL,
    "log_delivery_inf_type"       text COLLATE "pg_catalog"."default" NOT NULL,
    "log_delivery_inf_config"     jsonb                               NOT NULL,
    "audit_log_delivery_template" text COLLATE "pg_catalog"."default",
    "alarm_log_delivery_template" text COLLATE "pg_catalog"."default",
    "create_time"                 timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                 timestamp(6),
    "deleted"                     int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_log_delivery_inf_pkey" PRIMARY KEY ("log_delivery_inf_id"),
    CONSTRAINT "uk_log_delivery_inf_name" UNIQUE ("log_delivery_inf_name", "log_delivery_inf_type")
    )
;

ALTER TABLE "public"."t_log_delivery_inf"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_log_delivery_inf"."log_delivery_inf_id" IS '日志外送接口ID';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."log_delivery_inf_name" IS '日志外送接口名称';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."log_delivery_inf_type" IS '日志外送接口类型：kafka、syslog';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."log_delivery_inf_config" IS '日志外送配置JSON，不同的接口类型的配置不一样';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."audit_log_delivery_template" IS '审计日志外送模板';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."alarm_log_delivery_template" IS '告警日志外送模板';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_log_delivery_inf"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_log_delivery_inf_name" ON "public"."t_log_delivery_inf" IS '日志外送接口名称唯一键';

COMMENT ON TABLE "public"."t_log_delivery_inf" IS '日志外送接口';
-- ----------------------------
-- 日志外送接口配置表结束
-- ----------------------------
