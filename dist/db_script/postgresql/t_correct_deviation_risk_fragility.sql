
-- ----------------------------
-- 风险行为纠偏表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_correct_deviation_risk_fragility" (
                                                                             "correct_deviation_risk_fragility_id" int8 NOT NULL,
                                                                             "hengnao_api_call_log_id" int8 NOT NULL,
                                                                             "risk_fragility_id" int8 NOT NULL,
                                                                             "alarm_id" int8 NOT NULL,
                                                                             "api_id" int8 NOT NULL,
                                                                             "result" text COLLATE "pg_catalog"."default",
                                                                             "advisor" text COLLATE "pg_catalog"."default",
                                                                             "risk_level" int2 NOT NULL DEFAULT 0,
                                                                             "is_malicious" int2 NOT NULL DEFAULT 0,
                                                                             "attack_type" text COLLATE "pg_catalog"."default",
                                                                             "attack_payload" text COLLATE "pg_catalog"."default",
                                                                             "attack_analyze" text COLLATE "pg_catalog"."default",
                                                                             "is_success" int2,
                                                                             "status_code" text COLLATE "pg_catalog"."default",
                                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    "handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unhanled'::text,
    "attack_intent" text COLLATE "pg_catalog"."default",
    CONSTRAINT "t_correct_deviation_risk_fragility_pkey" PRIMARY KEY ("correct_deviation_risk_fragility_id")
    )
;

ALTER TABLE "public"."t_correct_deviation_risk_fragility"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."correct_deviation_risk_fragility_id" IS '风险行为纠偏主键ID';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."hengnao_api_call_log_id" IS '恒脑接口调用记录ID';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."risk_fragility_id" IS '脆弱性风险ID';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."alarm_id" IS '告警日志ID';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."result" IS '研判信息汇总';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."advisor" IS '风险研判处置建议';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."risk_level" IS '风险等级 0 未知 1 正常 2 恶意';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."is_malicious" IS '是否恶意攻击 0 未知 1 正常 2 恶意';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."attack_type" IS '攻击类型';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."attack_payload" IS '攻击载荷';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."attack_analyze" IS '攻击载荷解读信息';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."is_success" IS '攻击是否成功 0 否 1 是 2 未知';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."status_code" IS '状态码 0 成功 非0 失败';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."handle_status" IS '处理状态 unhandled 未处理 confirmed 已确认 handled 已处理';

COMMENT ON COLUMN "public"."t_correct_deviation_risk_fragility"."attack_intent" IS '攻击意图';

COMMENT ON TABLE "public"."t_correct_deviation_risk_fragility" IS '风险行为纠偏表';
-- ----------------------------
-- 风险行为纠偏表结束
-- ----------------------------
