-- ----------------------------
-- API资源更新数据表开始
-- ----------------------------
CREATE TABLE "public"."t_res_api_update_data" (
    "api_id" int8 NOT NULL,
    "req_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "api_src_domain" text COLLATE "pg_catalog"."default",
    "api_dest_domain" text COLLATE "pg_catalog"."default",
    "api_type" text COLLATE "pg_catalog"."default",
    "api_content_type" text COLLATE "pg_catalog"."default",
    "last_active_time" timestamp(6),
    "api_visit_num" int8,
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "is_scanning_assets" int2 NOT NULL DEFAULT 0,
    "api_no_repeat_data_volume" int8,
    "update_time" timestamp(6),
    "batch_id" text COLLATE "pg_catalog"."default" NOT NULL,
    CONSTRAINT "t_res_api_batch_id_pkey" PRIMARY KEY ("api_id", "batch_id")
) PARTITION BY LIST (
  "batch_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops"
)
;

ALTER TABLE "public"."t_res_api_update_data"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_res_api_update_data"."req_data_tag_name" IS '应用包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_api_update_data"."rsp_data_tag_name" IS '应用包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_src_domain" IS 'API访问域';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_dest_domain" IS 'API部署域';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_type" IS 'API类型';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_content_type" IS 'API返回类型';

COMMENT ON COLUMN "public"."t_res_api_update_data"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_visit_num" IS 'API访问量';

COMMENT ON COLUMN "public"."t_res_api_update_data"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_api_update_data"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_api_update_data"."is_scanning_assets" IS '是否扫描类资产(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_api_update_data"."api_no_repeat_data_volume" IS 'API去重数据量';

COMMENT ON COLUMN "public"."t_res_api_update_data"."update_time" IS '更新时间';

COMMENT ON COLUMN "public"."t_res_api_update_data"."batch_id" IS '更新批次ID';

COMMENT ON TABLE "public"."t_res_api_update_data" IS 'API资源更新数据表';
-- ----------------------------
-- API资源更新数据表结束
-- ----------------------------