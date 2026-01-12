
-- ----------------------------
-- 账号资源表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_account"
(
    "account_id"       int8                                NOT NULL,
    "account_value"    text COLLATE "pg_catalog"."default" NOT NULL,
    "account_comment"  text COLLATE "pg_catalog"."default",
    "account_life_cycle"   text COLLATE "pg_catalog"."default"          DEFAULT 'new'::text,
    "app_id"           int8,
    "req_data_tag_name"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "discover_time"    timestamp(6)                        NOT NULL DEFAULT now(),
    "last_active_time" timestamp(6),
    "last_relive_time" timestamp(6),
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "is_valid_login_user" int2 NOT NULL DEFAULT 1,
    "create_time"      timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"      timestamp(6),
    "deleted"          int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_account_is_valid_login_user_pkey" PRIMARY KEY ("account_id","is_valid_login_user"),
    CONSTRAINT "uk_account_value_app_id_is_valid_login_user" UNIQUE ("account_value", "app_id", "is_valid_login_user")
    )PARTITION BY LIST (is_valid_login_user);

ALTER TABLE "public"."t_res_account"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_account_value" ON "public"."t_res_account" USING btree (
    "account_value"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops" ASC
    NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_account_app" ON "public"."t_res_account" USING btree (
    "app_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_account"."account_id" IS '账号资源ID';

COMMENT ON COLUMN "public"."t_res_account"."account_value" IS '账号内容';

COMMENT ON COLUMN "public"."t_res_account"."account_comment" IS '账号备注说明';

COMMENT ON COLUMN "public"."t_res_account"."account_life_cycle" IS '账号生命周期：new新发现、active活跃、relive复活、offline疑似下线';

COMMENT ON COLUMN "public"."t_res_account"."app_id" IS '账号关联的应用ID';

COMMENT ON COLUMN "public"."t_res_account"."req_data_tag_name" IS '账号包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_account"."rsp_data_tag_name" IS '账号包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_account"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_res_account"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_account"."last_relive_time" IS '最近复活时间';

COMMENT ON COLUMN "public"."t_res_account"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_account"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_account"."is_valid_login_user" IS '是否有效账号(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_account"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_account"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_account"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_account_value_app_id_is_valid_login_user" ON "public"."t_res_account" IS '账号字面量、应用资源、是否有效账号唯一键';

COMMENT ON TABLE "public"."t_res_account" IS '账号资源';

COMMENT ON INDEX "public"."idx_account_value" IS '账号内容查询索引';

COMMENT ON INDEX "public"."idx_account_app" IS '账号所属应用查询索引';

CREATE TABLE IF NOT EXISTS t_res_account_valid_login_user PARTITION OF t_res_account FOR VALUES IN (1);

CREATE TABLE IF NOT EXISTS t_res_account_no_valid_login_user PARTITION OF t_res_account FOR VALUES IN (0);
-- ----------------------------
-- 账号资源表结束
-- ----------------------------
