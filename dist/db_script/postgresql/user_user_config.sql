
-- 用户相关配置表
CREATE TABLE IF NOT EXISTS "user_user_config"
(
    "id"       bigserial   NOT NULL,
    "user_id"  varchar(36) NOT NULL,
    "uc_key"   text        NOT NULL,
    "uc_value" text DEFAULT NULL,
    CONSTRAINT "user_user_config_pk" PRIMARY KEY ("id"),
    CONSTRAINT "user_user_config_un" UNIQUE ("user_id", "uc_key")
    );

COMMENT ON TABLE "user_user_config" IS '用户相关配置表';
COMMENT ON COLUMN "user_user_config"."id" IS 'id';
COMMENT ON COLUMN "user_user_config"."user_id" IS '配置所属用户ID';
COMMENT ON COLUMN "user_user_config"."uc_key" IS '配置的key';
COMMENT ON COLUMN "user_user_config"."uc_value" IS '配置的值';
