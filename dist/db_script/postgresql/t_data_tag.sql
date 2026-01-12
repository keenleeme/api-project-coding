
-- ----------------------------
-- 数据标签配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag" (
                                                     "data_tag_id" int8 NOT NULL,
                                                     "data_tag_name" text COLLATE "pg_catalog"."default",
                                                     "data_tag_comment" text COLLATE "pg_catalog"."default",
                                                     "data_tag_category_id" int8,
                                                     "data_tag_grade_id" int8,
                                                     "data_tag_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                     "data_tag_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                     "data_tag_rule_id" int2 NOT NULL DEFAULT '-1'::integer,
                                                     "data_tag_recognition_rule" jsonb NOT NULL,
                                                     "data_tag_sec_value_check_rule" jsonb NOT NULL DEFAULT '{}',
                                                     "data_tag_filter_rule" jsonb NOT NULL DEFAULT '[]',
                                                     "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_tag_pkey" PRIMARY KEY ("data_tag_id"),
    CONSTRAINT "uk_data_tag_name" UNIQUE ("data_tag_name")
    )
;

ALTER TABLE "public"."t_data_tag"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_id" IS '数据标签主键ID';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_name" IS '数据标签名称';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_comment" IS '数据标签描述';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_category_id" IS '数据标签分类ID';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_grade_id" IS '数据标签分级ID';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_status" IS '数据标签状态 disable 禁用，enable 启用';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_source" IS '数据标签来源 system 系统内置，user 用户添加';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_rule_id" IS '数据标签规则ID';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_recognition_rule" IS '数据标签识别规则';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_sec_value_check_rule" IS '数据标签二次校验规则';

COMMENT ON COLUMN "public"."t_data_tag"."data_tag_filter_rule" IS '数据标签过滤规则';

COMMENT ON COLUMN "public"."t_data_tag"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_tag"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_data_tag_name" ON "public"."t_data_tag" IS '数据标签名称唯一键';

COMMENT ON TABLE "public"."t_data_tag" IS '数据标签';

-- ----------------------------
-- 数据标签配置表结束
-- ----------------------------
