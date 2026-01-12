-- 用户表
CREATE TABLE IF NOT EXISTS "user_user"
(
    "user_id"         varchar(36) NOT NULL,
    "user_name"       text        NOT NULL,
    "user_desc"       text  DEFAULT NULL,
    "role_id"         varchar(36) NOT NULL,
    "enable"          boolean     NOT NULL,
    "password"        text        NOT NULL,
    "phone"           text  DEFAULT NULL,
    "email"           text  DEFAULT NULL,
    "auth_type"       jsonb DEFAULT NULL,
    "acl_ip"          jsonb DEFAULT NULL,
    "acl_time"        jsonb DEFAULT NULL,
    "tenant_id"       varchar(36) NOT NULL,
    "extend"          jsonb DEFAULT NULL,
    "pwd_modify_time" int8        NOT NULL,
    "created_at"      int8        NOT NULL,
    "asset_authority_type" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'all'::text,
    "desensitization_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
    CONSTRAINT "user_user_pk" PRIMARY KEY ("user_id"),
    CONSTRAINT "user_user_un" UNIQUE ("tenant_id", "user_name")
    );

COMMENT ON TABLE "user_user" IS '用户表';
COMMENT ON COLUMN "user_user"."user_id" IS '用户ID, uuid';
COMMENT ON COLUMN "user_user"."user_name" IS '用户名';
COMMENT ON COLUMN "user_user"."user_desc" IS '备注信息';
COMMENT ON COLUMN "user_user"."role_id" IS '角色';
COMMENT ON COLUMN "user_user"."enable" IS '启禁用(0:禁用;1:启用)';
COMMENT ON COLUMN "user_user"."password" IS '密码';
COMMENT ON COLUMN "user_user"."phone" IS '手机号码';
COMMENT ON COLUMN "user_user"."email" IS '邮箱地址';
COMMENT ON COLUMN "user_user"."auth_type" IS '认证方式';
COMMENT ON COLUMN "user_user"."acl_ip" IS 'IP访问控制';
COMMENT ON COLUMN "user_user"."acl_time" IS '时间访问控制';
COMMENT ON COLUMN "user_user"."tenant_id" IS '所属租户ID';
COMMENT ON COLUMN "user_user"."extend" IS '扩展字段';
COMMENT ON COLUMN "user_user"."pwd_modify_time" IS '密码更改时间';
COMMENT ON COLUMN "user_user"."created_at" IS '用户创建时间';
COMMENT ON COLUMN "user_user"."asset_authority_type" IS '资产权限类型';
COMMENT ON COLUMN "user_user"."desensitization_status" IS '敏感数据脱敏状态：enable 脱敏 disable 不脱敏';
