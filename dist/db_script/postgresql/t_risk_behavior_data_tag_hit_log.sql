
-- ----------------------------
-- 行为风险数据标签命中记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_behavior_data_tag_hit_log" (
                                                                           "risk_behavior_data_tag_hit_log_id" int8 NOT NULL,
                                                                           "risk_behavior_id" int8 NOT NULL,
                                                                           "risk_behavior_data_tag_hit_detail" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                                           "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_risk_behavior_data_tag_hit_log_pkey" PRIMARY KEY ("risk_behavior_data_tag_hit_log_id")
    )
;

ALTER TABLE "public"."t_risk_behavior_data_tag_hit_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."risk_behavior_data_tag_hit_log_id" IS '行为风险数据标签命中记录主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."risk_behavior_id" IS '行为风险主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."risk_behavior_data_tag_hit_detail" IS '数据标签详情';

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_behavior_data_tag_hit_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_risk_behavior_data_tag_hit_log" IS '行为风险数据标签命中记录表';
-- ----------------------------
-- 行为风险数据标签命中记录表结束
-- ----------------------------
