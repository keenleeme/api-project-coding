
-- ----------------------------
-- API合并日志记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS  "public"."t_res_api_merge_log" (
    "api_merge_log_id" int8 NOT NULL,
    "api_merge_template_id" int8 NOT NULL,
    "src_api_id" int8 NOT NULL,
    "target_api_id" int8 NOT NULL,
    "api_path" text COLLATE "pg_catalog"."default" NOT NULL,
    "api_path_segments" jsonb NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_api_merge_log_pkey" PRIMARY KEY ("api_merge_log_id")
)
;

ALTER TABLE "public"."t_res_api_merge_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_merge_log"."api_merge_log_id" IS '主键ID';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."api_merge_template_id" IS 'API合并模板ID';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."src_api_id" IS '合并来源API资源ID';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."target_api_id" IS '合并后的API资源ID';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."api_path" IS 'API接口路径';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."api_path_segments" IS 'API接口路径分段信息';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api_merge_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_api_merge_log" IS 'API合并日志记录表';
-- ----------------------------
-- API合并日志记录表结束
-- ----------------------------
