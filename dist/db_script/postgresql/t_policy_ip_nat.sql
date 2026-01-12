
-- ----------------------------
-- ip nat策略配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_ip_nat" (
                                                          "policy_ip_nat_id" int8 NOT NULL,
                                                          "policy_ip_nat_xff_key" text COLLATE "pg_catalog"."default" NOT NULL,
                                                          "policy_ip_nat_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                          "policy_ip_nat_priority" int4 NOT NULL,
                                                          "policy_ip_nat_ip_filter" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "policy_ip_nat_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                          "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 DEFAULT 0,
    "policy_ip_nat_place" jsonb NOT NULL,
    CONSTRAINT "t_ip_nat_config_pk" PRIMARY KEY ("policy_ip_nat_id")
    );

ALTER TABLE "public"."t_policy_ip_nat"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "t_policy_ip_nat_policy_ip_nat_xff_key_uindex" ON "public"."t_policy_ip_nat" USING btree (
    "policy_ip_nat_xff_key" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_id" IS 'ip nat策略配置主键ID';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_xff_key" IS 'XFF字段名称';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_status" IS 'ip nat 配置状态：enable 启用 disable 禁用';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_priority" IS '优先级';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_ip_filter" IS '排除账号范围：支持多个IP或IP段(英文逗号分隔)。例如：单个IP：192.168.1.10 IP地址段：192.168.1.1-192.168.1.255';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_source" IS 'ip nat 配置来源：system系统内置 user用户添加';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."deleted" IS '是否被删除：0未被删除 1已被删除';

COMMENT ON COLUMN "public"."t_policy_ip_nat"."policy_ip_nat_place" IS '位置：{"place":0,"customPlace":10} place：0-自定义 1-首位 2 末尾，选择place为0时，customPlce保存自定义位置值';

COMMENT ON TABLE "public"."t_policy_ip_nat" IS 'ip nat策略配置表';
-- ----------------------------
-- ip nat策略配置表结束
-- ----------------------------
