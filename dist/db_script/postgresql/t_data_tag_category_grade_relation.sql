
-- ----------------------------
-- 数据标签分类分级关联表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag_category_grade_relation" (
                                                                             "data_tag_category_grade_relation_id" int8 NOT NULL,
                                                                             "data_tag_id" int8 NOT NULL,
                                                                             "data_tag_category_id" int8 NOT NULL,
                                                                             "data_tag_grade_id" int8 NOT NULL,
                                                                             "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_tag_category_grade_relation_pkey" PRIMARY KEY ("data_tag_category_grade_relation_id"),
    CONSTRAINT "uk_data_tag_id_category_id" UNIQUE ("data_tag_id", "data_tag_category_id")
    )
;

ALTER TABLE "public"."t_data_tag_category_grade_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."data_tag_category_grade_relation_id" IS '数据标签分类分级关联表ID';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."data_tag_id" IS '数据标签ID';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."data_tag_category_id" IS '数据标签分类ID';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."data_tag_grade_id" IS '数据标签分级ID';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_tag_category_grade_relation"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_data_tag_id_category_id" ON "public"."t_data_tag_category_grade_relation" IS '数据标签ID和数据标签分类ID唯一键';

COMMENT ON TABLE "public"."t_data_tag_category_grade_relation" IS '数据标签分类分级关联表';

-- ----------------------------
-- 数据标签分类分级关联表结束
-- ----------------------------
