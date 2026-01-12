
-- ----------------------------
-- 账号提取配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_account_pick"
(
    "account_pick_id"          int8         NOT NULL,
    "account_pick_comment"     text COLLATE "pg_catalog"."default",
    "app_id"                   int8,
    "api_id"                   int8,
    "account_pick_status"      int2                  DEFAULT 1,
    "account_pick_location"    text COLLATE "pg_catalog"."default",
    "account_token_location"   text COLLATE "pg_catalog"."default",
    "account_pick_source"      text COLLATE "pg_catalog"."default",
    "account_pick_create_time" timestamp(0) NOT NULL DEFAULT now(),
    "create_time"              timestamp(6) NOT NULL DEFAULT now(),
    "update_time"              timestamp(6),
    "deleted"                  int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_account_pick_pkey" PRIMARY KEY ("account_pick_id"),
    CONSTRAINT "uk_account_pick_app_api" UNIQUE ("app_id", "api_id")
    )
;

ALTER TABLE "public"."t_account_pick"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_account_app_id" ON "public"."t_account_pick" USING btree (
    "app_id" "pg_catalog"."int8_ops" ASC NULLS
    LAST
    );

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_id" IS '账号提取配置ID';

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_comment" IS '账号提取配置注释说明';

COMMENT ON COLUMN "public"."t_account_pick"."app_id" IS '应用资源ID';

COMMENT ON COLUMN "public"."t_account_pick"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_status" IS '账号提取配置状态：1启用，0禁用';

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_location" IS '账号提取位置配置';

COMMENT ON COLUMN "public"."t_account_pick"."account_token_location" IS '账号登录凭证位置配置';

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_source" IS '账号提取配置来源：auto自动设置，user用户添加';

COMMENT ON COLUMN "public"."t_account_pick"."account_pick_create_time" IS '账号提取配置创建时间';

COMMENT ON COLUMN "public"."t_account_pick"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_account_pick"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_account_pick"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_account_pick_app_api" ON "public"."t_account_pick" IS '同一应用和API下账号提取唯一';

COMMENT ON TABLE "public"."t_account_pick" IS '账号提取配置';

COMMENT ON INDEX "public"."idx_account_app_id" IS '应用ID查询索引';
-- ----------------------------
-- 账号提取配置表结束
-- ----------------------------
