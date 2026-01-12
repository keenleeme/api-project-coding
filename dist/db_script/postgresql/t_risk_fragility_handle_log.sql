
-- ----------------------------
-- 脆弱性风险处置记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_fragility_handle_log" (
    "risk_fragility_handle_log_id" int8 NOT NULL,
    "risk_fragility_id" int8 NOT NULL,
    "risk_fragility_handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unhandled'::text,
    "risk_fragility_handle_comment" text COLLATE "pg_catalog"."default",
    "handle_user_id" text COLLATE "pg_catalog"."default",
    "risk_fragility_handle_time" timestamp(6) NOT NULL DEFAULT now(),
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_risk_fragility_handle_log_pkey" PRIMARY KEY ("risk_fragility_handle_log_id")
    )
;

ALTER TABLE "public"."t_risk_fragility_handle_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."risk_fragility_handle_log_id" IS '脆弱性风险处理记录主键ID';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."risk_fragility_id" IS '脆弱性风险主键ID';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."risk_fragility_handle_status" IS '脆弱性风险处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."risk_fragility_handle_comment" IS '脆弱性风险处理备注说明';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."handle_user_id" IS '处理用户ID';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."risk_fragility_handle_time" IS '脆弱性风险处理时间';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_fragility_handle_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_risk_fragility_handle_log" IS '脆弱性风险处理记录表';

-- ----------------------------
-- 脆弱性风险处置记录表结束
-- ----------------------------
