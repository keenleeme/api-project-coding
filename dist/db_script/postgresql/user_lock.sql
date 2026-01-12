-- 锁定用户表
CREATE TABLE IF NOT EXISTS "user_lock"
(
    "id"          bigserial NOT NULL,
    "login_info"  text      NOT NULL,
    "lock_expire" int8      NOT NULL,
    CONSTRAINT "user_lock_pk" PRIMARY KEY ("id")
    );

COMMENT ON TABLE "user_lock" IS '锁定用户表';
COMMENT ON COLUMN "user_lock"."id" IS 'id';
COMMENT ON COLUMN "user_lock"."login_info" IS '登录标识，由用户名与租户组成的';
COMMENT ON COLUMN "user_lock"."lock_expire" IS '锁定截止时间';
