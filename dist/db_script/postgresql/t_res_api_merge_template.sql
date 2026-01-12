
-- ----------------------------
-- API合并模板表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_api_merge_template" (
                                                                   "api_merge_template_id" int8 NOT NULL,
                                                                   "app_id" int8 NOT NULL,
                                                                   "api_id" int8 NOT NULL,
                                                                   "api_method" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                   "api_path" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                   "api_path_segments" jsonb NOT NULL,
                                                                   "api_path_segments_length" int2 NOT NULL,
                                                                   "api_path_segments_template" jsonb NOT NULL,
                                                                   "api_param_config" jsonb NOT NULL,
                                                                   "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_api_merge_template_pkey" PRIMARY KEY ("api_merge_template_id")
    )
;

ALTER TABLE "public"."t_res_api_merge_template"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_merge_template_id" IS '主键ID';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."app_id" IS '应用主键ID';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_id" IS 'API主键ID';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_method" IS 'API接口方法';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_path" IS 'API接口路径';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_path_segments" IS 'API接口路径分段信息';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_path_segments_length" IS 'API接口路径分段长度';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_path_segments_template" IS 'API接口路径分段信息模板';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."api_param_config" IS 'API参数位置配置';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api_merge_template"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_api_merge_template" IS 'API合并模板表';
-- ----------------------------
-- API合并模板表结束
-- ----------------------------
