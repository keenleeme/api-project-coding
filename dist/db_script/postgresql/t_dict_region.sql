
-- ----------------------------
-- 地域名称字典表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_dict_region" (
                                                        "region_dict_id" int8 NOT NULL,
                                                        "region_dict_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                        "region_dict_code" text COLLATE "pg_catalog"."default",
                                                        "region_dict_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'system'::text,
                                                        "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 DEFAULT 0,
    CONSTRAINT "t_dict_region_pkey" PRIMARY KEY ("region_dict_id"),
    CONSTRAINT "uk_region_dict_name" UNIQUE ("region_dict_name")
    )
;

ALTER TABLE "public"."t_dict_region"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_dict_region"."region_dict_id" IS '地域主键ID';

COMMENT ON COLUMN "public"."t_dict_region"."region_dict_name" IS '地域名称';

COMMENT ON COLUMN "public"."t_dict_region"."region_dict_code" IS '地域代码';

COMMENT ON COLUMN "public"."t_dict_region"."region_dict_source" IS '地域来源';

COMMENT ON COLUMN "public"."t_dict_region"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_dict_region"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_dict_region"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_region_dict_name" ON "public"."t_dict_region" IS '地域名称唯一键';

COMMENT ON TABLE "public"."t_dict_region" IS '地域名称字典表';
-- ----------------------------
-- 地域名称字典表结束
-- ----------------------------
