
-- ----------------------------
-- API资源开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_api"
(
    "api_id"            int8         NOT NULL,
    "api_name"          text COLLATE "pg_catalog"."default",
    "api_method"        text COLLATE "pg_catalog"."default",
    "api_path"          text COLLATE "pg_catalog"."default",
    "app_id"            int8,
    "api_life_cycle"    text COLLATE "pg_catalog"."default"          DEFAULT 'new'::text,
    "api_content_type"  text COLLATE "pg_catalog"."default",
    "api_dest_domain"  text COLLATE "pg_catalog"."default",
    "api_visit_num"     int8 DEFAULT 1,
    "api_risk_fragility_count" int8 DEFAULT 0,
    "discover_time"     timestamp(6) NOT NULL               DEFAULT now(),
    "last_active_time"  timestamp(6),
    "last_relive_time"  timestamp(6),
    "req_data_tag_name"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "api_src_domain"    text COLLATE "pg_catalog"."default",
    "api_no_repeat_data_volume" int8 NOT NULL DEFAULT 0,
    "api_class"         text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'api'::text,
    "api_type"          text COLLATE "pg_catalog"."default",
    "api_path_segments" jsonb,
    "api_param_config"  jsonb,
    "api_segments_mask"  int8 NOT NULL DEFAULT -1,
    "api_hash"          int8 NOT NULL DEFAULT 0,
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "is_scanning_assets" int2 NOT NULL DEFAULT 0,
    "ai_interpretation_is_api" int2,
    "ai_interpretation_is_api_analysis" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_type" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_type_analysis" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_data" text COLLATE "pg_catalog"."default",
    "ai_interpretation_business_data_analysis" text COLLATE "pg_catalog"."default",
    "create_time"       timestamp(6) NOT NULL               DEFAULT now(),
    "update_time"       timestamp(6),
    "deleted"           int2         NOT NULL               DEFAULT 0,
    CONSTRAINT "t_res_api_is_scanning_assets_pkey" PRIMARY KEY ("api_id","is_scanning_assets")
    ) PARTITION BY LIST (is_scanning_assets);
;

ALTER TABLE "public"."t_res_api"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_api_class" ON "public"."t_res_api" USING btree (
    "api_class"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops" ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_api_type" ON "public"."t_res_api" USING btree (
    "api_type" COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops" ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_app_id" ON "public"."t_res_api" USING btree (
    "app_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_api_param_config" ON "public"."t_res_api" USING btree (
    "api_param_config" "pg_catalog"."jsonb_ops" ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_api_path_segments" ON "public"."t_res_api" USING gin (
    "api_path_segments" "pg_catalog"."jsonb_path_ops"
    );

CREATE INDEX IF NOT EXISTS "idx_api_path" ON "public"."t_res_api" USING btree (
    md5("api_path")
    );

CREATE INDEX IF NOT EXISTS "idx_api_risk_fragility_count" ON "public"."t_res_api" USING btree(
    "api_risk_fragility_count" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

create index if not exists "idx_api_hash" on "public"."t_res_api"  ("api_hash");

CREATE UNIQUE INDEX IF NOT EXISTS "uk_app_id_api_method_api_path_is_scanning_assets"
    ON "public"."t_res_api" ("app_id", "api_method", MD5("api_path"), "is_scanning_assets");

COMMENT ON COLUMN "public"."t_res_api"."api_id" IS 'API主键ID';

COMMENT ON COLUMN "public"."t_res_api"."api_name" IS 'API名称';

COMMENT ON COLUMN "public"."t_res_api"."api_method" IS 'API接口方法';

COMMENT ON COLUMN "public"."t_res_api"."api_path" IS 'API接口路径';

COMMENT ON COLUMN "public"."t_res_api"."app_id" IS '应用资源ID';

COMMENT ON COLUMN "public"."t_res_api"."api_life_cycle" IS 'API生命周期：new新发现、active活跃、relive复活、offline疑似下线';

COMMENT ON COLUMN "public"."t_res_api"."api_content_type" IS 'API返回类型';

COMMENT ON COLUMN "public"."t_res_api"."api_dest_domain" IS 'API部署域';

COMMENT ON COLUMN "public"."t_res_api"."api_visit_num" IS 'API访问量';

COMMENT ON COLUMN "public"."t_res_api"."api_risk_fragility_count" IS '脆弱性风险数量(不统计已排除的脆弱性风险)';

COMMENT ON COLUMN "public"."t_res_api"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_res_api"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_api"."last_relive_time" IS '最近复活时间';

COMMENT ON COLUMN "public"."t_res_api"."req_data_tag_name" IS '应用包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_api"."rsp_data_tag_name" IS '应用包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_api"."api_src_domain" IS 'API访问域';

COMMENT ON COLUMN "public"."t_res_api"."api_no_repeat_data_volume" IS 'API去重数据量';

COMMENT ON COLUMN "public"."t_res_api"."api_class" IS 'API分类';

COMMENT ON COLUMN "public"."t_res_api"."api_type" IS 'API类型';

COMMENT ON COLUMN "public"."t_res_api"."api_path_segments" IS 'API接口路径分段信息：{"0:"user","1":"1234"}';

COMMENT ON COLUMN "public"."t_res_api"."api_param_config" IS 'API参数位置配置：[{"apiParamIndex": 0, "apiParamName": "id", "apiParamExample": "123"}]';

COMMENT ON COLUMN "public"."t_res_api"."api_segments_mask" IS 'API参数信息掩码';

COMMENT ON COLUMN "public"."t_res_api"."api_hash" IS 'API哈希值';

COMMENT ON COLUMN "public"."t_res_api"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_api"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_api"."is_scanning_assets" IS '是否扫描类资产(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_is_api" IS 'AI解读是否为API 0 否 1 是';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_is_api_analysis" IS 'AI解读是否为API分析描述';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_business_type" IS 'AI解读业务类型';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_business_type_analysis" IS 'AI解读业务类型分析描述';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_business_data" IS 'AI解读业务数据';

COMMENT ON COLUMN "public"."t_res_api"."ai_interpretation_business_data_analysis" IS 'AI解读业务数据分析描述';

COMMENT ON COLUMN "public"."t_res_api"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON INDEX "public"."uk_app_id_api_method_api_path_is_scanning_assets" IS '应用资源ID、API请求方法、API路径及是否是扫描资产唯一键';

COMMENT ON TABLE "public"."t_res_api" IS 'API资源';

COMMENT ON INDEX "public"."idx_api_class" IS 'API class 查询索引';

COMMENT ON INDEX "public"."idx_api_type" IS 'API类型查询索引';

COMMENT ON INDEX "public"."idx_app_id" IS 'API所属的应用ID查询索引';

COMMENT ON INDEX "public"."idx_api_hash" IS 'API哈希索引';

CREATE TABLE IF NOT EXISTS t_res_api_scan PARTITION OF t_res_api FOR VALUES IN (1);

CREATE TABLE IF NOT EXISTS t_res_api_no_scan PARTITION OF t_res_api FOR VALUES IN (0);
-- ----------------------------
-- API资源结束
-- ----------------------------
