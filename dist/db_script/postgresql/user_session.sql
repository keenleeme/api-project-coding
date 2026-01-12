-- session表
CREATE TABLE IF NOT EXISTS "user_session"
(
    "sess_key"    varchar(36) NOT NULL,
    "sess_value"  jsonb       NOT NULL,
    "sess_expire" int8        NOT NULL,
    CONSTRAINT "user_session_pk" PRIMARY KEY ("sess_key")
    );

COMMENT ON TABLE "user_session" IS 'session表';
COMMENT ON COLUMN "user_session"."sess_key" IS 'sessionID';
COMMENT ON COLUMN "user_session"."sess_value" IS 'session的内容';
COMMENT ON COLUMN "user_session"."sess_expire" IS '过期时间';




