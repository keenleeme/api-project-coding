-- ----------------------------
-- 应用资源更新数据表 开始
-- ----------------------------
CREATE TABLE "public"."t_res_app_update_data" (
    "app_id" int8 NOT NULL,
    "app_name" text COLLATE "pg_catalog"."default",
    "app_ip_port" text[] COLLATE "pg_catalog"."default",
    "proto_app" text COLLATE "pg_catalog"."default",
    "app_dest_domain" text COLLATE "pg_catalog"."default",
    "app_src_domain" text COLLATE "pg_catalog"."default",
    "app_visit_num" int8 DEFAULT 0,
    "last_active_time" timestamp(6),
    "req_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "is_scanning_assets" int2 NOT NULL DEFAULT 0,
    "update_time" timestamp(6),
    "batch_id" text COLLATE "pg_catalog"."default" NOT NULL,
    CONSTRAINT "t_res_app_batch_id_pkey" PRIMARY KEY ("app_id", "batch_id")
) PARTITION BY LIST (
  "batch_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops"
)
;

ALTER TABLE "public"."t_res_app_update_data"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_app_update_data"."app_id" IS '应用ID';

COMMENT ON COLUMN "public"."t_res_app_update_data"."app_name" IS '应用名称(自动识别)';

COMMENT ON COLUMN "public"."t_res_app_update_data"."proto_app" IS '应用层协议';

COMMENT ON COLUMN "public"."t_res_app_update_data"."app_dest_domain" IS '应用部署域';

COMMENT ON COLUMN "public"."t_res_app_update_data"."app_src_domain" IS '应用访问域';

COMMENT ON COLUMN "public"."t_res_app_update_data"."app_visit_num" IS '应用访问量';

COMMENT ON COLUMN "public"."t_res_app_update_data"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_app_update_data"."req_data_tag_name" IS '应用包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_app_update_data"."rsp_data_tag_name" IS '应用包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_app_update_data"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_app_update_data"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_app_update_data"."is_scanning_assets" IS '是否扫描类资产(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_app_update_data"."update_time" IS '修改时间';

COMMENT ON TABLE "public"."t_res_app_update_data" IS '应用资源更新数据表';
-- ----------------------------
-- 应用资源更新数据表结束
-- ----------------------------