
-- ----------------------------
-- 行为策略指定API和App关联表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_behavior_api_app_relation" (
                                                                             "t_policy_behavior_api_app_relation_id" int8 NOT NULL,
                                                                             "app_id" int8 NOT NULL,
                                                                             "policy_behavior_id" int8 NOT NULL,
                                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_behavior_api_app_relation_pk" PRIMARY KEY ("t_policy_behavior_api_app_relation_id")
    )
;

ALTER TABLE "public"."t_policy_behavior_api_app_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."t_policy_behavior_api_app_relation_id" IS '行为策略指定API和App关联主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."app_id" IS '应用资源主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."policy_behavior_id" IS '行为风险策略主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_behavior_api_app_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_behavior_api_app_relation" IS '行为策略指定API和App关联表';
-- ----------------------------
-- 行为策略指定API和App关联表结束
-- ----------------------------

-- ----------------------------
-- 行为策略指定API和Api关联表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_behavior_api_api_relation" (
                                                                             "t_policy_behavior_api_api_relation_id" int8 NOT NULL,
                                                                             "api_id" int8 NOT NULL,
                                                                             "policy_behavior_id" int8 NOT NULL,
                                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_behavior_api_api_relation_pk" PRIMARY KEY ("t_policy_behavior_api_api_relation_id")
    )
;

ALTER TABLE "public"."t_policy_behavior_api_api_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."t_policy_behavior_api_api_relation_id" IS '行为策略指定API和API关联主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."api_id" IS 'API资源主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."policy_behavior_id" IS '行为风险策略主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_behavior_api_api_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_behavior_api_api_relation" IS '行为策略指定API和API关联表';
-- ----------------------------
-- 行为策略指定API和Api关联表结束
-- ----------------------------
