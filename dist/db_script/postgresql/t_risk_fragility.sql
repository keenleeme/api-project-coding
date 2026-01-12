
-- ----------------------------
-- 脆弱性风险表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_fragility" (
                                                           "risk_fragility_id" int8 NOT NULL,
                                                           "app_id" int8 NOT NULL,
                                                           "api_id" int8 NOT NULL,
                                                           "alarm_id" int8 NOT NULL,
                                                           "policy_fragility_id" int8 NOT NULL,
                                                           "policy_fragility_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                           "policy_fragility_level" int2 NOT NULL DEFAULT 3,
                                                           "discover_time" timestamp(6) NOT NULL DEFAULT now(),
    "last_active_time" timestamp(6),
    "risk_fragility_curr_handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unhandled'::text,
    "risk_fragility_curr_handle_comment" text COLLATE "pg_catalog"."default",
    "risk_fragility_curr_handle_user_id" text COLLATE "pg_catalog"."default",
    "risk_fragility_curr_handle_time" timestamp(6),
    "is_no_more_alarm" int2 NOT NULL DEFAULT 0,
    "ai_interpretation_result" text COLLATE "pg_catalog"."default",
    "ai_interpretation_is_malicious" int2,
    "ai_interpretation_is_success" int2,
    "ai_interpretation_advisor" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    "risk_fragility_rsp_success" int2 NOT NULL DEFAULT 1,
    CONSTRAINT "t_risk_fragility_pkey" PRIMARY KEY ("risk_fragility_id"),
    CONSTRAINT "uk_api_policy_fragility_id" UNIQUE ("api_id", "policy_fragility_id")
    )
;

ALTER TABLE "public"."t_risk_fragility"
    OWNER TO "postgres";

CREATE INDEX "idx_discover_time" ON "public"."t_risk_fragility" USING btree (
    "discover_time" "pg_catalog"."timestamp_ops" ASC NULLS LAST
    );

CREATE INDEX "idx_last_active_time" ON "public"."t_risk_fragility" USING btree (
    "last_active_time" "pg_catalog"."timestamp_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_id" IS '脆弱性风险主键ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."app_id" IS '应用资源ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."alarm_id" IS '告警ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."policy_fragility_id" IS '脆弱性风险策略ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."policy_fragility_name" IS '脆弱性策略名称';

COMMENT ON COLUMN "public"."t_risk_fragility"."policy_fragility_level" IS '脆弱性策略严重等级 1-低 2-中 3-高';

COMMENT ON COLUMN "public"."t_risk_fragility"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_risk_fragility"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_curr_handle_status" IS '脆弱性风险当前处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复';

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_curr_handle_comment" IS '脆弱性风险当前处理备注说明';

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_curr_handle_user_id" IS '脆弱性风险当前处理用户ID';

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_curr_handle_time" IS '脆弱性风险当前处理时间';

COMMENT ON COLUMN "public"."t_risk_fragility"."is_no_more_alarm" IS '是否不再告警 0 否 1 是';

COMMENT ON COLUMN "public"."t_risk_fragility"."ai_interpretation_result" IS 'AI解读研判信息汇总';

COMMENT ON COLUMN "public"."t_risk_fragility"."ai_interpretation_is_malicious" IS 'AI解读是否为攻击行为 0 未知 1 正常 2 恶意';

COMMENT ON COLUMN "public"."t_risk_fragility"."ai_interpretation_is_success" IS 'AI解读是否攻击成功 0 是 1 否 2 未知';

COMMENT ON COLUMN "public"."t_risk_fragility"."ai_interpretation_advisor" IS 'AI解读研判处置建议';

COMMENT ON COLUMN "public"."t_risk_fragility"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_fragility"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_fragility"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON COLUMN "public"."t_risk_fragility"."risk_fragility_rsp_success" IS '脆弱风险最后一次响应状态 默认1，成功1，失败0,尝试2';

COMMENT ON CONSTRAINT "uk_api_policy_fragility_id" ON "public"."t_risk_fragility" IS 'API资源和风险策略唯一键';

COMMENT ON INDEX "public"."idx_discover_time" IS '脆弱性风险发现时间索引';

COMMENT ON INDEX "public"."idx_last_active_time" IS '脆弱性风险最近活跃时间索引';

COMMENT ON TABLE "public"."t_risk_fragility" IS '脆弱性风险';

-- ----------------------------
-- 脆弱性风险表结束
-- ----------------------------
