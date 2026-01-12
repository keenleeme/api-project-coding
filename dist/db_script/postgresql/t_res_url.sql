
-- ----------------------------
-- URL资源表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_url"
(
    "url_id"                    int8                                NOT NULL,
    "url_name"                  text COLLATE "pg_catalog"."default",
    "http_method"               text COLLATE "pg_catalog"."default",
    "url_path"                  text COLLATE "pg_catalog"."default",
    "app_id"                    int8,
    "api_life_cycle"            text COLLATE "pg_catalog"."default"          DEFAULT 'new'::text,
    "url_content_type"          text COLLATE "pg_catalog"."default",
    "url_src_domain"            text COLLATE "pg_catalog"."default",
    "url_dest_domain"           text COLLATE "pg_catalog"."default",
    "url_visit_num"             int8                                         DEFAULT 1,
    "discover_time"             timestamp(6)                        NOT NULL DEFAULT now(),
    "last_active_time"          timestamp(6),
    "last_relive_time"          timestamp(6),
    "req_data_tag_name"         text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name"         text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "sip"                       text COLLATE "pg_catalog"."default",
    "rsp_code"                  text COLLATE "pg_catalog"."default",
    "api_no_repeat_data_volume" int8                                NOT NULL DEFAULT 0,
    "url_type"                  text COLLATE "pg_catalog"."default",
    "api_path_segments"         jsonb,
    "api_param_config"          jsonb,
    "is_depart_frontier"        int2                                NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2                                NOT NULL DEFAULT 0,
    "is_scanning_assets"        int2                                NOT NULL DEFAULT 0,
    "ai_interpretation_is_api"  int2,
    "ai_interpretation_is_api_analysis" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_type" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_type_analysis" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_data" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_data_analysis" text COLLATE "pg_catalog"."default",
    "create_time"               timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"               timestamp(6),
    "deleted"                   int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_url_is_scanning_assets_pkey" PRIMARY KEY ("url_id","is_scanning_assets")
    ) PARTITION BY LIST (is_scanning_assets);


ALTER TABLE "public"."t_res_url"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_url_app_id" ON "public"."t_res_url" USING btree (
    "app_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

CREATE UNIQUE INDEX IF NOT EXISTS "idx_url_path_app_method_is_scanning_assets" ON "public"."t_res_url" USING btree (
    "http_method" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
    md5(url_path) COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
    "app_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
    "is_scanning_assets"
    );

COMMENT ON COLUMN "public"."t_res_url"."url_id" IS 'URL主键ID';

COMMENT ON COLUMN "public"."t_res_url"."url_name" IS 'URL名称';

COMMENT ON COLUMN "public"."t_res_url"."http_method" IS 'URL接口方法';

COMMENT ON COLUMN "public"."t_res_url"."url_path" IS 'URL接口路径';

COMMENT ON COLUMN "public"."t_res_url"."app_id" IS '应用资源ID';

COMMENT ON COLUMN "public"."t_res_url"."api_life_cycle" IS 'API生命周期：new新发现、active活跃、relive复活、offline疑似下线（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."url_content_type" IS 'URL返回类型';

COMMENT ON COLUMN "public"."t_res_url"."url_src_domain" IS 'URL访问域';

COMMENT ON COLUMN "public"."t_res_url"."url_dest_domain" IS 'URL部署域';

COMMENT ON COLUMN "public"."t_res_url"."url_visit_num" IS 'URL访问量';

COMMENT ON COLUMN "public"."t_res_url"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_res_url"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_url"."last_relive_time" IS '最近复活时间';

COMMENT ON COLUMN "public"."t_res_url"."req_data_tag_name" IS '包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_url"."rsp_data_tag_name" IS '包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_url"."sip" IS '源IP，多个用逗号隔开';

COMMENT ON COLUMN "public"."t_res_url"."rsp_code" IS '响应码，多个用逗号隔开';

COMMENT ON COLUMN "public"."t_res_url"."api_no_repeat_data_volume" IS 'API去重数据量（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."url_type" IS 'URL类型';

COMMENT ON COLUMN "public"."t_res_url"."api_path_segments" IS 'API接口路径分段信息：{"0:"user","1":"1234"}（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."api_param_config" IS 'API参数位置配置：[{"apiParamIndex": 0, "apiParamName": "id", "apiParamExample": "123"}]（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)（从API移动时保留的信息）';

COMMENT ON COLUMN "public"."t_res_url"."is_scanning_assets" IS '是否扫描类资产(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_is_api" IS 'AI解读是否为API 0 否 1 是';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_is_api_analysis" IS 'AI解读是否为API分析描述';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_business_type" IS 'AI解读业务类型';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_business_type_analysis" IS 'AI解读业务类型分析描述';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_business_data" IS 'AI解读业务数据';

COMMENT ON COLUMN "public"."t_res_url"."ai_interpretation_business_data_analysis" IS 'AI解读业务数据分析描述';

COMMENT ON COLUMN "public"."t_res_url"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_url"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_url"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_url" IS 'URL资源';

COMMENT ON INDEX "public"."idx_url_app_id" IS 'URL所属的应用ID查询索引';

COMMENT ON INDEX "public"."idx_url_path_app_method_is_scanning_assets" IS '应用资源ID、URL请求方法、URL路径及是否是扫描唯资产一索引';

CREATE TABLE IF NOT EXISTS t_res_url_scan PARTITION OF t_res_url FOR VALUES IN (1);

CREATE TABLE IF NOT EXISTS t_res_url_no_scan PARTITION OF t_res_url FOR VALUES IN (0);
-- ----------------------------
-- URL资源表结束
-- ----------------------------
