
-- ----------------------------
-- 数据标签分类分级模板配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag_classification_template" (
                                                                             "data_tag_classification_template_id" int8 NOT NULL,
                                                                             "data_tag_classification_template_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    "data_tag_classification_template_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'disable'::text,
    CONSTRAINT "t_data_tag_classification_template_pkey" PRIMARY KEY ("data_tag_classification_template_id"),
    CONSTRAINT "uk_classification_template_name" UNIQUE ("data_tag_classification_template_name")
    )
;

ALTER TABLE "public"."t_data_tag_classification_template"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."data_tag_classification_template_id" IS '数据标签分类分级模板ID';

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."data_tag_classification_template_name" IS '数据标签分类分级模板名称';

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON COLUMN "public"."t_data_tag_classification_template"."data_tag_classification_template_status" IS '数据标签分类分级模板状态 enable 启用 disable 禁用';

COMMENT ON CONSTRAINT "uk_classification_template_name" ON "public"."t_data_tag_classification_template" IS '数据标签分类分级模板名称唯一键';

COMMENT ON TABLE "public"."t_data_tag_classification_template" IS '数据标签分类分级模板';

-- ----------------------------
-- 数据标签分类分级模板配置表结束
-- ----------------------------
