
-- ----------------------------
-- 行为风险表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_behavior" (
                                                          "risk_behavior_id" int8 NOT NULL,
                                                          "policy_behavior_id" int8 NOT NULL,
                                                          "policy_behavior_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "policy_behavior_level" int2 NOT NULL DEFAULT 3,
                                                          "alarm_id" int8 NOT NULL,
                                                          "risk_behavior_body_info" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                          "risk_behavior_body_class" text COLLATE "pg_catalog"."default" NOT NULL,
                                                          "risk_behavior_hit_num" int8 NOT NULL DEFAULT 1,
                                                          "risk_behavior_data_tag_num" int8 NOT NULL DEFAULT 0,
                                                          "risk_behavior_req_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "risk_behavior_rsp_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "risk_behavior_sip_region_name" text COLLATE "pg_catalog"."default",
                                                          "risk_behavior_curr_handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "risk_behavior_curr_handle_comment" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "risk_behavior_curr_handle_user_id" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                          "risk_behavior_curr_handle_time" timestamp(6) NOT NULL DEFAULT now(),
    "discover_time" timestamp(6) NOT NULL DEFAULT now(),
    "last_active_time" timestamp(6),
    "is_no_more_alarm" int2 NOT NULL DEFAULT 0,
    "ai_interpretation_analysis_conclusion" int2,
    "ai_interpretation_analysis_reason" text COLLATE "pg_catalog"."default",
    "ai_interpretation_other_risk" text COLLATE "pg_catalog"."default",
    "ai_interpretation_other_risk_reason" text COLLATE "pg_catalog"."default",
    "ai_interpretation_audit_id" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_risk_behavior_pk" PRIMARY KEY ("risk_behavior_id")
    )
;

ALTER TABLE "public"."t_risk_behavior"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "t_risk_behavior_risk_behavior_body_info_policy_behavior_id_uind" ON "public"."t_risk_behavior" USING btree (
    "risk_behavior_body_info" "pg_catalog"."jsonb_ops" ASC NULLS LAST,
    "policy_behavior_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_id" IS '行为风险主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior"."policy_behavior_id" IS '行为策略主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior"."policy_behavior_name" IS '行为风险策略名称';

COMMENT ON COLUMN "public"."t_risk_behavior"."policy_behavior_level" IS '行为风险策略等级：1低风险，2中风险，3高风险';

COMMENT ON COLUMN "public"."t_risk_behavior"."alarm_id" IS '告警日志主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_body_info" IS '行为风险触发主体信息';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_body_class" IS '行为风险触发主体类别：ip IP，account 账号';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_hit_num" IS '行为风险命中数';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_data_tag_num" IS '行为风险数据量';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_req_data_tag_name" IS '行为风险请求数据标签';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_rsp_data_tag_name" IS '行为风险返回数据标签';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_sip_region_name" IS '行为风险访问IP所属地域名称';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_curr_handle_status" IS '行为风险当前处置状态：unhandled未处理，excluded已排除，confirmed已确认';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_curr_handle_comment" IS '行为风险当前处置备注';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_curr_handle_user_id" IS '行为风险处置账号主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior"."risk_behavior_curr_handle_time" IS '行为风险当前处置时间';

COMMENT ON COLUMN "public"."t_risk_behavior"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_risk_behavior"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_risk_behavior"."is_no_more_alarm" IS '是否不再告警 0 否 1 是';

COMMENT ON COLUMN "public"."t_risk_behavior"."ai_interpretation_analysis_conclusion" IS 'AI解读研判结论';

COMMENT ON COLUMN "public"."t_risk_behavior"."ai_interpretation_analysis_reason" IS 'AI解读研判理由';

COMMENT ON COLUMN "public"."t_risk_behavior"."ai_interpretation_other_risk" IS 'AI解读额外风险研判结论';

COMMENT ON COLUMN "public"."t_risk_behavior"."ai_interpretation_other_risk_reason" IS 'AI解读额外风险研判理由';

COMMENT ON COLUMN "public"."t_risk_behavior"."ai_interpretation_audit_id" IS 'AI解读额外风险关联的审计日志ID';

COMMENT ON COLUMN "public"."t_risk_behavior"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_behavior"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_behavior"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_risk_behavior" IS '行为风险表';
-- ----------------------------
-- 行为风险表结束
-- ----------------------------
