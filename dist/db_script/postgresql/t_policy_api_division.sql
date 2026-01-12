
-- ----------------------------
-- API划分策略表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_api_division" (
                                                                "policy_api_division_id" int8 NOT NULL,
                                                                "policy_api_division_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                "policy_api_division_rule_config" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                                "policy_api_division_comment" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                                "policy_api_division_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                                "policy_api_division_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                                "policy_api_division_type" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'api'::text,
                                                                "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 1,
    CONSTRAINT "t_policy_api_division_pk" PRIMARY KEY ("policy_api_division_id")
    )
;

ALTER TABLE "public"."t_policy_api_division"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "t_policy_api_division_policy_api_division_name_uindex" ON "public"."t_policy_api_division" USING btree (
    "policy_api_division_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_id" IS 'API划分策略主键ID';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_name" IS 'API划分策略名称';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_rule_config" IS 'API划分策略规则组配置详情';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_comment" IS 'API划分策略说明';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_status" IS 'API划分策略状态：enable启用 disable禁用';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_source" IS 'API划分策略来源：system系统内置，user用户创建';

COMMENT ON COLUMN "public"."t_policy_api_division"."policy_api_division_type" IS 'API划分策略类型：api API划分，url URL划分';

COMMENT ON COLUMN "public"."t_policy_api_division"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_api_division"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_api_division"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_api_division" IS 'API划分策略表';
-- ----------------------------
-- API划分策略表结束
-- ----------------------------
