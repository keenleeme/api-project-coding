
-- ----------------------------
-- ssl证书策略配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_ssl_cert" (
                                                            "policy_ssl_cert_id" int8 NOT NULL,
                                                            "policy_ssl_cert_key" text COLLATE "pg_catalog"."default" NOT NULL,
                                                            "policy_ssl_cert_password" text COLLATE "pg_catalog"."default",
                                                            "policy_ssl_cert_file_path" text COLLATE "pg_catalog"."default",
                                                            "policy_ssl_cert_file_md5" text COLLATE "pg_catalog"."default",
                                                            "policy_ssl_cert_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                            "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 DEFAULT 0,
    CONSTRAINT "t_policy_ssl_cert_pk" PRIMARY KEY ("policy_ssl_cert_id"));

ALTER TABLE "public"."t_policy_ssl_cert"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_id" IS 'ssl证书策略配置主键ID';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_key" IS 'ssl证书私钥名称';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_password" IS 'ssl证书私钥密码';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_file_path" IS 'ssl证书文件路径';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_file_md5" IS 'ssl证书文件MD5';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."policy_ssl_cert_status" IS 'ssl证书状态：enable-启用 disable-禁用';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_ssl_cert"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_ssl_cert" IS 'ssl证书策略配置表';
-- ----------------------------
-- ssl证书策略配置表结束
-- ----------------------------
