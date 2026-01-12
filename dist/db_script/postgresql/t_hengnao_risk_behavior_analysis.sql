
-- ----------------------------
-- 恒脑行为风险研判表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_hengnao_risk_behavior_analysis" (
                                                                           "hengnao_risk_behavior_analysis_id" int8 NOT NULL,
                                                                           "hengnao_api_call_log_id" int8 NOT NULL,
                                                                           "risk_behavior_id" int8 NOT NULL,
                                                                           "audit_id" text COLLATE "pg_catalog"."default",
                                                                           "policy_behavior_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                           "analysis_conclusion" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                           "analysis_reason" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                           "other_risk" text COLLATE "pg_catalog"."default",
                                                                           "other_risk_reason" text COLLATE "pg_catalog"."default",
                                                                           "status_code" text COLLATE "pg_catalog"."default",
                                                                           "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_hengnao_risk_behavior_analysis_pkey" PRIMARY KEY ("hengnao_risk_behavior_analysis_id")
    )
;

ALTER TABLE "public"."t_hengnao_risk_behavior_analysis"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."hengnao_risk_behavior_analysis_id" IS '恒脑行为风险研判ID';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."hengnao_api_call_log_id" IS '恒脑接口调用记录ID';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."risk_behavior_id" IS '行为风险ID';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."audit_id" IS '审计日志ID';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."policy_behavior_name" IS '行为风险策略名称';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."analysis_conclusion" IS '研判结论 误报；真实；无法判断';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."analysis_reason" IS '研判理由';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."other_risk" IS '额外风险研判结论';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."other_risk_reason" IS '额外风险研判理由';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."status_code" IS '状态码0成功 非o 失败';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_hengnao_risk_behavior_analysis"."deleted" IS '是否被删除：O未被删除，1已被删除';

COMMENT ON TABLE "public"."t_hengnao_risk_behavior_analysis" IS '恒脑行为风险研判表';
-- ----------------------------
-- 恒脑行为风险研判表结束
-- ----------------------------
