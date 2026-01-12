
-- ----------------------------
-- 数据标签分类配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag_category" (
                                                              "data_tag_category_id" int8 NOT NULL,
                                                              "data_tag_classification_template_id" int8,
                                                              "data_tag_category_first_sub_class" text COLLATE "pg_catalog"."default" NOT NULL,
                                                              "data_tag_category_second_sub_class" text COLLATE "pg_catalog"."default",
                                                              "data_tag_category_third_sub_class" text COLLATE "pg_catalog"."default",
                                                              "data_tag_category_fourth_sub_class" text COLLATE "pg_catalog"."default",
                                                              "data_tag_category_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                              "data_tag_category_code" text COLLATE "pg_catalog"."default",
                                                              "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_tag_category_pkey" PRIMARY KEY ("data_tag_category_id"),
    CONSTRAINT "uk_data_tag_category_name" UNIQUE ("data_tag_classification_template_id", "data_tag_category_name")
    )
;

ALTER TABLE "public"."t_data_tag_category"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_id" IS '数据标签分类ID';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_classification_template_id" IS '数据标签分类分级模板ID';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_first_sub_class" IS '数据标签分类一级子类';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_second_sub_class" IS '数据标签分类二级子类';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_third_sub_class" IS '数据标签分类三级子类';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_fourth_sub_class" IS '数据标签分类四级子类';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_name" IS '数据标签分类名称';

COMMENT ON COLUMN "public"."t_data_tag_category"."data_tag_category_code" IS '数据标签分类编码';

COMMENT ON COLUMN "public"."t_data_tag_category"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag_category"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_tag_category"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_data_tag_category_name" ON "public"."t_data_tag_category" IS '数据标签分类名称唯一键';

COMMENT ON TABLE "public"."t_data_tag_category" IS '数据标签分类';

-- ----------------------------
-- 数据标签分类配置表结束
-- ----------------------------
