
-- ----------------------------
-- 行为风险处置记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_behavior_handle_log" (
                                                                     "risk_behavior_handle_log_id" int8 NOT NULL,
                                                                     "risk_behavior_id" int8 NOT NULL,
                                                                     "risk_behavior_handle_user_id" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                                     "risk_behavior_handle_status" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                     "risk_behavior_handle_comment" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                                     "risk_behavior_handle_time" timestamp(6) NOT NULL DEFAULT now(),
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_risk_behavior_handle_log_pkey" PRIMARY KEY ("risk_behavior_handle_log_id")
    )
;

ALTER TABLE "public"."t_risk_behavior_handle_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_handle_log_id" IS '行为风险处置记录主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_id" IS '行为风险主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_handle_user_id" IS '行为风险处置账号主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_handle_status" IS '行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_handle_comment" IS '行为风险处置备注';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."risk_behavior_handle_time" IS '行为风险处置时间';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_behavior_handle_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_risk_behavior_handle_log" IS '行为风险处置记录表';
-- ----------------------------
--行为风险处置记录表结束
-- ----------------------------
