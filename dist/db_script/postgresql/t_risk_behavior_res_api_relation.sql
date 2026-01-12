
-- ----------------------------
-- 行为风险与API资源关联表开始
-- ----------------------------
CREATE TABLE "public"."t_risk_behavior_res_api_relation" (
                                                             "risk_behavior_res_api_relation_id" int8 NOT NULL,
                                                             "risk_behavior_id" int8 NOT NULL,
                                                             "api_id" int8 NOT NULL,
                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
                                                             "update_time" timestamp(6),
                                                             "deleted" int2 NOT NULL DEFAULT 0,
                                                             CONSTRAINT "t_risk_behavior_res_api_relation_pkey" PRIMARY KEY ("risk_behavior_res_api_relation_id"),
                                                             CONSTRAINT "risk_behavior_id_res_api_id_uk" UNIQUE ("risk_behavior_id", "api_id")
)
;

ALTER TABLE "public"."t_risk_behavior_res_api_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."risk_behavior_res_api_relation_id" IS '行为风险与API资源关联表的主键ID';

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."risk_behavior_id" IS '行为风险ID';

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_risk_behavior_res_api_relation"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "risk_behavior_id_res_api_id_uk" ON "public"."t_risk_behavior_res_api_relation" IS '行为风险ID与API资源的唯一键';

COMMENT ON TABLE "public"."t_risk_behavior_res_api_relation" IS '行为风险与API资源关联表';
-- ----------------------------
-- 行为风险与API资源关联表结束
-- ----------------------------
