
-- ----------------------------
-- 应用拆分记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_split_record_log"
(
    "res_app_split_record_log_id" int8                                NOT NULL,
    "app_name"                    text COLLATE "pg_catalog"."default",
    "app_ip_port"                 text[] COLLATE "pg_catalog"."default",
    "app_domain"                  text COLLATE "pg_catalog"."default",
    "app_status"                  text COLLATE "pg_catalog"."default",
    "app_split_rule_condition"    text COLLATE "pg_catalog"."default",
    "app_split_desc"    text COLLATE "pg_catalog"."default",
    "app_split_time"              timestamp(6),
    "create_time"                 timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                 timestamp(6),
    "deleted"                     int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_app_split_record_log_pkey" PRIMARY KEY ("res_app_split_record_log_id")
    );

ALTER TABLE "public"."t_res_app_split_record_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."res_app_split_record_log_id" IS '应用拆分记录日志主键Id';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_name" IS '应用名称';
COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_ip_port" IS '应用IP端口集合';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_domain" IS '应用域名(即host)';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_status" IS '应用状态';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_split_rule_condition" IS '应用拆分规则条件';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."app_split_time" IS '应用拆分时间';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_app_split_record_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_app_split_record_log" IS '应用拆分记录';
-- ----------------------------
-- 应用拆分记录表结束
-- ----------------------------
