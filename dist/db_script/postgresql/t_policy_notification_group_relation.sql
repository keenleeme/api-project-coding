
-- ----------------------------
-- 策略与通知配置分组关联表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_notification_group_relation" (
                                                                               "t_policy_notification_group_relation_id" int8 NOT NULL,
                                                                               "notification_group_id" int8 NOT NULL,
                                                                               "policy_id" int8 NOT NULL,
                                                                               "policy_class" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                               "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_notification_group_relation_pk" PRIMARY KEY ("t_policy_notification_group_relation_id")
    )
;

ALTER TABLE "public"."t_policy_notification_group_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."t_policy_notification_group_relation_id" IS '策略与通知配置分组关联主键ID';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."notification_group_id" IS '通知分组配置ID';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."policy_id" IS '策略主键ID';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."policy_class" IS '策略类型 fragility 脆弱性风险策略 behavior 行为风险策';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_notification_group_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_notification_group_relation" IS '策略与通知配置分组关联表';
-- ----------------------------
-- 策略与通知配置分组关联表结束
-- ----------------------------
