
-- ----------------------------
-- API资源原始数据表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_api_origin_data" (
                                                                "id" int8 NOT NULL,
                                                                "api_id" int8 NOT NULL,
                                                                "sip" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                "rsp_code" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_api_origin_data_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_api_id" UNIQUE ("api_id")
    )
;

ALTER TABLE "public"."t_res_api_origin_data"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_origin_data"."id" IS '主键ID';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."api_id" IS 'API主键ID';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."sip" IS '源IP，多个用 ‘,’ 连接';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."rsp_code" IS '响应码，多个用 ‘,’ 连接';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api_origin_data"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_api_id" ON "public"."t_res_api_origin_data" IS 'API资源ID唯一键';

COMMENT ON TABLE "public"."t_res_api_origin_data" IS 'API资源原始数据表';
-- ----------------------------
-- API资源原始数据表结束
-- ----------------------------
