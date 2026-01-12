
-- ----------------------------
-- API类型打标规则表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_api_type_mark_rule" (
                                                               "api_type_mark_rule_id" int8 NOT NULL,
                                                               "api_type_mark_rule_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                               "api_type_mark_rule_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                               "api_type_mark_rule_config" jsonb,
                                                               "api_type_mark_rule_comment" text COLLATE "pg_catalog"."default",
                                                               "api_type_mark_rule_source" text COLLATE "pg_catalog"."default" DEFAULT 'user'::text,
                                                               "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_api_type_mark_rule_pkey" PRIMARY KEY ("api_type_mark_rule_id"),
    CONSTRAINT "uk_api_type_mark_name" UNIQUE ("api_type_mark_rule_name")
    )
;

ALTER TABLE "public"."t_api_type_mark_rule"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_id" IS 'API类型打标规则ID';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_name" IS 'API类型打标规则名称';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_status" IS 'API类型打标规则状态：enable启用，disable禁用';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_config" IS 'API类型打标规则配置信息';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_comment" IS 'API类型打标规则备注说明';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."api_type_mark_rule_source" IS 'API类型打标规则来源：system系统内置，user用户添加';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_api_type_mark_rule"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_api_type_mark_name" ON "public"."t_api_type_mark_rule" IS '相同分类中的过滤规则名称唯一';

COMMENT ON TABLE "public"."t_api_type_mark_rule" IS 'API类型打标规则';
-- ----------------------------
-- API类型打标规则表结束
-- ----------------------------
