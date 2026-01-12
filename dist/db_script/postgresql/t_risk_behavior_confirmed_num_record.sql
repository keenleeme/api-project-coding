
-- ----------------------------
-- 行为风险已确认数量记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_risk_behavior_confirmed_num_record" (
                                                                               "id" int8 NOT NULL,
                                                                               "statistics_date" timestamp(6) NOT NULL,
    "confirmed_num" int8 NOT NULL,
    "increasing_num" int8 NOT NULL,
    "app_id" int8,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_risk_behavior_confirmed_num_record_pkey" PRIMARY KEY ("id")
    )
;

ALTER TABLE "public"."t_risk_behavior_confirmed_num_record"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."id" IS '主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."statistics_date" IS '统计日期';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."confirmed_num" IS '已确认数量';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."increasing_num" IS '新增已确认数量';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."app_id" IS '应用资源主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_behavior_confirmed_num_record"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_risk_behavior_confirmed_num_record" IS '行为风险已确认数量记录表';

-- ----------------------------
-- 行为风险已确认数量记录表结束
-- ----------------------------
