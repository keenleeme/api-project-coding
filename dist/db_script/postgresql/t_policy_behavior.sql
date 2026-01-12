
-- ----------------------------
-- 行为策略表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_behavior" (
                                                            "policy_behavior_id" int8 NOT NULL,
                                                            "policy_behavior_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                            "policy_behavior_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                            "policy_behavior_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                            "policy_behavior_desc" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                            "policy_behavior_level" int2 NOT NULL DEFAULT 3,
                                                            "policy_behavior_body" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                            "policy_behavior_api" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                            "policy_behavior_notification" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                            "policy_behavior_check_rule" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                            "policy_behavior_ignore_rule" jsonb NOT NULL DEFAULT '[]'::jsonb,
                                                            "policy_behavior_protocol" jsonb NOT NULL DEFAULT '[]'::jsonb,
                                                            "policy_behavior_log_type" jsonb NOT NULL DEFAULT '[]'::jsonb,
                                                            "policy_behavior_type" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'aas'::text,
                                                            "policy_behavior_risk_type" text COLLATE "pg_catalog"."default",
                                                            "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_behavior_pk" PRIMARY KEY ("policy_behavior_id")
    )
;

ALTER TABLE "public"."t_policy_behavior"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "t_policy_behavior_policy_behavior_name_uindex" ON "public"."t_policy_behavior" USING btree (
    "policy_behavior_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_id" IS '行为风险策略主键ID';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_name" IS '行为风险策略名称';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_status" IS '行为风险策略状态：disable未启用，enable启用';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_source" IS '行为风险策略来源：system系统内置，user用户添加';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_desc" IS '行为风险策略描述';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_level" IS '行为风险策略等级：1低风险，2中风险，3高风险';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_body" IS '行为风险策略主体';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_api" IS '行为风险指定API';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_notification" IS '行为风险通知方式';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_check_rule" IS '行为风险策略检测规则配置';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_ignore_rule" IS '行为风险策略例外规则配置';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_protocol" IS '行为风险指定协议';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_log_type" IS '行为风险指定日志类型';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_type" IS '行为风险策略类型 aas, dataEye';

COMMENT ON COLUMN "public"."t_policy_behavior"."policy_behavior_risk_type" IS '行为策略风险类型';

COMMENT ON COLUMN "public"."t_policy_behavior"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_behavior"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_behavior"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_behavior" IS '行为策略表';
-- ----------------------------
-- 行为策略表结束
-- ----------------------------
