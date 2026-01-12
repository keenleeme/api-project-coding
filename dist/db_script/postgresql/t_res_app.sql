
-- ----------------------------
-- 应用资源表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app" (
                                                    "app_id" int8 NOT NULL,
                                                    "app_name" text COLLATE "pg_catalog"."default",
                                                    "app_name_user" text COLLATE "pg_catalog"."default",
                                                    "app_name_view" text GENERATED ALWAYS AS (CASE WHEN app_name_user IS NULL OR app_name_user = '' THEN app_name ELSE app_name_user END) STORED,
    "app_ip_port" text[] COLLATE "pg_catalog"."default" NOT NULL,
    "proto_app" text COLLATE "pg_catalog"."default",
    "app_main_class" text COLLATE "pg_catalog"."default",
    "app_sub_class" text COLLATE "pg_catalog"."default",
    "app_life_cycle" text COLLATE "pg_catalog"."default" DEFAULT 'new'::text,
    "app_domain" text COLLATE "pg_catalog"."default",
    "app_dest_domain" text COLLATE "pg_catalog"."default",
    "app_src_domain" text COLLATE "pg_catalog"."default",
    "app_visit_num" int8 DEFAULT 0,
    "discover_time" timestamp(6) NOT NULL DEFAULT now(),
    "last_active_time" timestamp(6),
    "last_relive_time" timestamp(6),
    "req_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "rsp_data_tag_name" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "app_status" text COLLATE "pg_catalog"."default" DEFAULT 'unidentified'::text,
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "is_scanning_assets" int2 NOT NULL DEFAULT 0,
    "url_prefix" text COLLATE "pg_catalog"."default",
    "split_src_app_id" int8,
    "llm_audit_enable" int2 NOT NULL DEFAULT 0,
    "llm_type" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_app_is_scanning_assets_pkey" PRIMARY KEY ("app_id","is_scanning_assets")
    )PARTITION BY LIST (is_scanning_assets);

ALTER TABLE "public"."t_res_app"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_app_class" ON "public"."t_res_app" USING btree (
    "app_main_class" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
    "app_sub_class" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_app_status" ON "public"."t_res_app" USING btree (
    "app_status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_app"."app_id" IS '应用ID';

COMMENT ON COLUMN "public"."t_res_app"."app_name" IS '应用名称(自动识别)';

COMMENT ON COLUMN "public"."t_res_app"."app_name_user" IS '应用名称(用户设置)';

COMMENT ON COLUMN "public"."t_res_app"."app_name_view" IS '应用名称(生成字段，用于封装前端展示逻辑)';

COMMENT ON COLUMN "public"."t_res_app"."proto_app" IS '应用层协议';

COMMENT ON COLUMN "public"."t_res_app"."app_main_class" IS '应用主类别';

COMMENT ON COLUMN "public"."t_res_app"."app_sub_class" IS '应用子类别';

COMMENT ON COLUMN "public"."t_res_app"."app_life_cycle" IS '应用生命周期：new新发现、active活跃、relive复活、offline疑似下线';

COMMENT ON COLUMN "public"."t_res_app"."app_domain" IS '应用域名';

COMMENT ON COLUMN "public"."t_res_app"."app_dest_domain" IS '应用部署域';

COMMENT ON COLUMN "public"."t_res_app"."app_src_domain" IS '应用访问域';

COMMENT ON COLUMN "public"."t_res_app"."app_visit_num" IS '应用访问量';

COMMENT ON COLUMN "public"."t_res_app"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_res_app"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_app"."last_relive_time" IS '最近复活时间';

COMMENT ON COLUMN "public"."t_res_app"."req_data_tag_name" IS '应用包含的请求数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_app"."rsp_data_tag_name" IS '应用包含的返回数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_app"."app_status" IS '应用状态：unimportant不重要、confirmed确认、pivotal关键、unidentified未标识';

COMMENT ON COLUMN "public"."t_res_app"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_app"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_app"."is_scanning_assets" IS '是否扫描类资产(0-否 1-是)';

COMMENT ON COLUMN "public"."t_res_app"."url_prefix" IS 'url前缀';

COMMENT ON COLUMN "public"."t_res_app"."split_src_app_id" IS '拆分来源应用ID（父应用ID），代表此应用是从哪个父应用拆出来的';

COMMENT ON COLUMN "public"."t_res_app"."llm_audit_enable" IS '是否开启大模型审计：0-关闭 1-开启';

COMMENT ON COLUMN "public"."t_res_app"."llm_type" IS '大模型类型：Ollama OpenAI Dify';

COMMENT ON COLUMN "public"."t_res_app"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_app"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_app" IS '应用资源';

COMMENT ON INDEX "public"."idx_app_class" IS '应用类别查询索引';

COMMENT ON INDEX "public"."idx_app_status" IS '应用状态查询索引';

CREATE TABLE IF NOT EXISTS t_res_app_scan PARTITION OF t_res_app FOR VALUES IN (1);

CREATE TABLE IF NOT EXISTS t_res_app_no_scan PARTITION OF t_res_app FOR VALUES IN (0);
-- ----------------------------
-- 应用资源表结束
-- ----------------------------
