
-- ----------------------------
-- 策略与APP资源例外关联表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_res_app_ignore_relation" (
                                                                           "t_policy_res_app_ignore_relation_id" int8 NOT NULL,
                                                                           "policy_id" int8 NOT NULL,
                                                                           "policy_class" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                           "app_id" int8 NOT NULL,
                                                                           "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_res_app_relation_pkey" PRIMARY KEY ("t_policy_res_app_ignore_relation_id"),
    CONSTRAINT "uk_policy_app_id" UNIQUE ("policy_id", "app_id")
    )
;

ALTER TABLE "public"."t_policy_res_app_ignore_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."t_policy_res_app_ignore_relation_id" IS '策略与APP资源例外关联表ID';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."policy_id" IS '策略ID';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."policy_class" IS '策略类型 fragility 脆弱性风险策略 behavior 行为风险策略';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."app_id" IS 'APP资源ID';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_res_app_ignore_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_policy_app_id" ON "public"."t_policy_res_app_ignore_relation" IS '策略ID与APP资源ID唯一键';

COMMENT ON TABLE "public"."t_policy_res_app_ignore_relation" IS '策略与APP资源例外关联表';

-- ----------------------------
-- 策略与APP资源例外关联表结束
-- ----------------------------
