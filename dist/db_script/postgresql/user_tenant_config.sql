
-- 租户的相关配置
CREATE TABLE IF NOT EXISTS "user_tenant_config"
(
    "id"        bigserial   NOT NULL,
    "tenant_id" varchar(36) NOT NULL,
    "tc_key"    text        NOT NULL,
    "tc_value"  text DEFAULT NULL,
    CONSTRAINT "user_tenant_config_pk" PRIMARY KEY ("id"),
    CONSTRAINT "user_tenant_config_un" UNIQUE ("tenant_id", "tc_key")
    );

COMMENT ON TABLE "user_tenant_config" IS '租户的相关配置';
COMMENT ON COLUMN "user_tenant_config"."id" IS 'id';
COMMENT ON COLUMN "user_tenant_config"."tenant_id" IS '配置所属租户ID';
COMMENT ON COLUMN "user_tenant_config"."tc_key" IS '配置的key';
COMMENT ON COLUMN "user_tenant_config"."tc_value" IS '配置的值';