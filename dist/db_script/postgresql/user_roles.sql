-- 角色表
CREATE TABLE IF NOT EXISTS "user_roles"
(
    "role_id"    varchar(36) NOT NULL,
    "role_name"  text        NOT NULL,
    "role_desc"  text DEFAULT NULL,
    "role_auth"  jsonb       NOT NULL,
    "tenant_id"  varchar(36) NOT NULL,
    "created_at" int8        NOT NULL,
    CONSTRAINT "user_roles_pk" PRIMARY KEY ("role_id"),
    CONSTRAINT "user_roles_un" UNIQUE ("tenant_id", "role_name")
    );

COMMENT ON TABLE "user_roles" IS '角色表';
COMMENT ON COLUMN "user_roles"."role_id" IS '角色ID, uuid';
COMMENT ON COLUMN "user_roles"."role_name" IS '角色名';
COMMENT ON COLUMN "user_roles"."role_desc" IS '备注信息';
COMMENT ON COLUMN "user_roles"."role_auth" IS '角色可访问的api组';
COMMENT ON COLUMN "user_roles"."tenant_id" IS '所属租户';
COMMENT ON COLUMN "user_roles"."created_at" IS '角色创建时间';
