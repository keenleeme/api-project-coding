
-- ----------------------------
-- 数据标签分级配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag_grade" (
                                                           "data_tag_grade_id" int8 NOT NULL,
                                                           "data_tag_grade_level" int2 NOT NULL,
                                                           "data_tag_grade_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                           "data_tag_grade_comment" text COLLATE "pg_catalog"."default",
                                                           "data_tag_grade_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                           "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_tag_grade_pkey" PRIMARY KEY ("data_tag_grade_id"),
    CONSTRAINT "uk_data_tag_grade_level" UNIQUE ("data_tag_grade_level"),
    CONSTRAINT "uk_data_tag_grade_name" UNIQUE ("data_tag_grade_name")
    )
;

ALTER TABLE "public"."t_data_tag_grade"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag_grade"."data_tag_grade_id" IS '数据标签分级主键ID';

COMMENT ON COLUMN "public"."t_data_tag_grade"."data_tag_grade_level" IS '数据标签分级级别';

COMMENT ON COLUMN "public"."t_data_tag_grade"."data_tag_grade_name" IS '数据标签分级名称';

COMMENT ON COLUMN "public"."t_data_tag_grade"."data_tag_grade_comment" IS '数据标签分级描述';

COMMENT ON COLUMN "public"."t_data_tag_grade"."data_tag_grade_source" IS '数据标签分级来源 system 系统内置 user 用户创建';

COMMENT ON COLUMN "public"."t_data_tag_grade"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag_grade"."update_time" IS '	修改时间';

COMMENT ON COLUMN "public"."t_data_tag_grade"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_data_tag_grade_level" ON "public"."t_data_tag_grade" IS '数据标签分级级别唯一键';

COMMENT ON CONSTRAINT "uk_data_tag_grade_name" ON "public"."t_data_tag_grade" IS '数据标签分级名称唯一键';

COMMENT ON TABLE "public"."t_data_tag_grade" IS '数据标签分级表';

-- ----------------------------
-- 数据标签分级配置表结束
-- ----------------------------
