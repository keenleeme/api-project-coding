
-- ----------------------------
-- 业务数据标签表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_tag_business" (
                                                              "data_tag_business_id" int8 NOT NULL,
                                                              "data_tag_business_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                              "data_tag_business_desc" text COLLATE "pg_catalog"."default",
                                                              "data_tag_business_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                              "data_tag_business_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                              "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_tag_business_pkey" PRIMARY KEY ("data_tag_business_id"),
    CONSTRAINT "t_data_tag_business_name" UNIQUE ("data_tag_business_name")
    )
;

ALTER TABLE "public"."t_data_tag_business"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_data_tag_business"."data_tag_business_id" IS '业务数据标签主键ID';

COMMENT ON COLUMN "public"."t_data_tag_business"."data_tag_business_name" IS '业务数据标签名称';

COMMENT ON COLUMN "public"."t_data_tag_business"."data_tag_business_desc" IS '业务数据标签描述';

COMMENT ON COLUMN "public"."t_data_tag_business"."data_tag_business_status" IS '业务数据标签状态 enable：启用 disable：禁用';

COMMENT ON COLUMN "public"."t_data_tag_business"."data_tag_business_source" IS '业务数据标签来源 system：系统内置 user：用户添加';

COMMENT ON COLUMN "public"."t_data_tag_business"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_tag_business"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_tag_business"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "t_data_tag_business_name" ON "public"."t_data_tag_business" IS '业务数据标签名称唯一键';

COMMENT ON TABLE "public"."t_data_tag_business" IS '业务数据标签表';
-- ----------------------------
-- 业务数据标签表结束
-- ----------------------------
