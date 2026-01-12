-- 密码错误日志表
CREATE TABLE IF NOT EXISTS "user_passwd_err_log"
(
    "id"         bigserial NOT NULL,
    "login_info" text      NOT NULL,
    "created_at" int8      NOT NULL,
    CONSTRAINT "user_passwd_err_log_pk" PRIMARY KEY ("id")
    );

COMMENT ON TABLE "user_passwd_err_log" IS '密码错误日志表';
COMMENT ON COLUMN "user_passwd_err_log"."id" IS 'id';
COMMENT ON COLUMN "user_passwd_err_log"."login_info" IS '登录标识，由用户名与租户组成的';
COMMENT ON COLUMN "user_passwd_err_log"."created_at" IS '发生时间';
