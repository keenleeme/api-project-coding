
-- ----------------------------
-- API纠偏表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_correct_deviation_api" (
                                                                  "correct_deviation_api_id" int8 NOT NULL,
                                                                  "hengnao_api_call_log_id" int8 NOT NULL,
                                                                  "api_id" int8 NOT NULL,
                                                                  "is_api" int2,
                                                                  "is_api_analysis" text COLLATE "pg_catalog"."default",
                                                                  "status_code" text COLLATE "pg_catalog"."default",
                                                                  "handle_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'unhandled'::text,
                                                                  "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_correct_deviation_api_pkey" PRIMARY KEY ("correct_deviation_api_id")
    )
;

ALTER TABLE "public"."t_correct_deviation_api"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_correct_deviation_api"."correct_deviation_api_id" IS 'API纠偏主键ID';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."hengnao_api_call_log_id" IS '恒脑接口调用记录ID';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."is_api" IS '是否为API 0 否 1 是';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."is_api_analysis" IS '是否为API分析描述';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."status_code" IS '状态码';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."handle_status" IS '处理状态 unhandled 未处理 ignored 已忽略 handled 已处理';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_correct_deviation_api"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_correct_deviation_api" IS 'API纠偏表';
-- ----------------------------
-- API纠偏表结束
-- ----------------------------
