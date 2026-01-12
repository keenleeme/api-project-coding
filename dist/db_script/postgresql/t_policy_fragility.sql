
-- ----------------------------
-- 脆弱性风险策略配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_fragility" (
    "policy_fragility_id" int8 NOT NULL,
    "policy_fragility_name" text COLLATE "pg_catalog"."default" NOT NULL,
    "policy_fragility_handle_proposal" text COLLATE "pg_catalog"."default",
    "policy_fragility_usable_way" text COLLATE "pg_catalog"."default",
    "policy_fragility_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
    "policy_fragility_level" int2 NOT NULL DEFAULT 3,
    "policy_fragility_notification" jsonb,
    "policy_fragility_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
    "policy_fragility_check_rule" jsonb NOT NULL,
    "policy_fragility_ignore_rule" jsonb,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    "ids_tag_id" int4,
    "ids_rule_count" int4,
    "default_alarm_result" text COLLATE "pg_catalog"."default",
    "policy_fragility_risk_type" text COLLATE "pg_catalog"."default",
    CONSTRAINT "t_policy_fragility_pkey" PRIMARY KEY ("policy_fragility_id"),
    CONSTRAINT "uk_policy_fragility_name" UNIQUE ("policy_fragility_name")
    )
;

ALTER TABLE "public"."t_policy_fragility"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_policy_fragility_level" ON "public"."t_policy_fragility" USING btree (
    "policy_fragility_level" "pg_catalog"."int2_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_id" IS '脆弱性策略主键ID';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_name" IS '脆弱性策略名称';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_handle_proposal" IS '脆弱性策略处置建议';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_usable_way" IS '脆弱性策略可被利用方式';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_status" IS '脆弱性策略状态 disable 禁用，enable 启用';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_level" IS '脆弱性策略严重等级 1-低 2-中 3-高';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_notification" IS '脆弱性策略通知方式';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_source" IS '脆弱性策略来源 system 系统内置，user 用户创建';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_check_rule" IS '脆弱性策略检测规则配置信息';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_ignore_rule" IS '脆弱性策略例外规则配置信息';

COMMENT ON COLUMN "public"."t_policy_fragility"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_fragility"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_fragility"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_policy_fragility_name" ON "public"."t_policy_fragility" IS '脆弱性策略名称唯一键';

COMMENT ON TABLE "public"."t_policy_fragility" IS '脆弱性策略配置';

COMMENT ON INDEX "public"."idx_policy_fragility_level" IS '脆弱性风险策略严重等级索引';

COMMENT ON COLUMN "public"."t_policy_fragility"."ids_tag_id" IS 'ids规则标签ID';

COMMENT ON COLUMN "public"."t_policy_fragility"."ids_rule_count" IS 'ids详细规则数量';

COMMENT ON COLUMN "public"."t_policy_fragility"."default_alarm_result" IS '默认告警结果';

COMMENT ON COLUMN "public"."t_policy_fragility"."policy_fragility_risk_type" IS '脆弱性策略类型';
-- ----------------------------
-- 脆弱性风险策略配置表结束
-- ----------------------------
