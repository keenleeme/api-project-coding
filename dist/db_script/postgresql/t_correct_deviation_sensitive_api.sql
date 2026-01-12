
-- ----------------------------
-- 敏感API纠偏表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_correct_deviation_sensitive_api" (
                                                                            "correct_deviation_sensitive_api_id" int8 NOT NULL,
                                                                            "hengnao_api_call_log_id" int8 NOT NULL,
                                                                            "api_id" int8 NOT NULL,
                                                                            "api_desc" text COLLATE "pg_catalog"."default",
                                                                            "api_desc_analysis" text COLLATE "pg_catalog"."default",
                                                                            "api_type" text COLLATE "pg_catalog"."default",
                                                                            "result" text COLLATE "pg_catalog"."default",
                                                                            "sensitive_info_tags" text COLLATE "pg_catalog"."default",
                                                                            "status_code" text COLLATE "pg_catalog"."default",
                                                                            "handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unhanled'::text,
                                                                            "audit_id" int8,
                                                                            "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_correct_deviation_sensitive_api_pkey" PRIMARY KEY ("correct_deviation_sensitive_api_id")
    )
;

ALTER TABLE "public"."t_correct_deviation_sensitive_api"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."correct_deviation_sensitive_api_id" IS '敏感API纠偏主键ID';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."hengnao_api_call_log_id" IS '恒脑接口调用记录ID';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."api_desc" IS 'API描述信息';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."api_desc_analysis" IS 'API描述信息分析描述';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."api_type" IS 'API接口类型';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."result" IS '标签分析结果';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."sensitive_info_tags" IS '敏感API标签以及标签评估依据';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."status_code" IS '状态码';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."handle_status" IS '处理状态 unhandled 未处理 confirmed 已确认 handled 已处理';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."audit_id" IS '审计日志ID';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_correct_deviation_sensitive_api"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_correct_deviation_sensitive_api" IS '敏感API纠偏表';
-- ----------------------------
-- 敏感API纠偏表结束
-- ----------------------------
