
-- ----------------------------
-- ids规则表开始
-- ----------------------------
CREATE TABLE "public"."t_policy_ids_rule" (
                                              "ids_rule_id" text COLLATE "pg_catalog"."default" NOT NULL,
                                              "ids_rule_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                              "ids_rule_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                              "ids_tag_id" int4 NOT NULL,
                                              "create_time" timestamp(6) NOT NULL DEFAULT now(),
                                              "update_time" timestamp(6),
                                              "deleted" int2 NOT NULL DEFAULT 0,
                                              CONSTRAINT "t_policy_ids_rule_pkey" PRIMARY KEY ("ids_rule_id")
)
;

ALTER TABLE "public"."t_policy_ids_rule"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_ids_rule"."ids_rule_id" IS '规则id';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."ids_rule_name" IS 'ids规则名称';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."ids_rule_status" IS 'ids规则状态 disable 禁用，enable 启用';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."ids_tag_id" IS 'ids规则标签ID';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_ids_rule"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_policy_ids_rule" IS 'ids规则表';
-- ----------------------------
-- ids规则表结束
-- ----------------------------
