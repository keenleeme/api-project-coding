
-- ----------------------------
-- 恒脑接口调用记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_hengnao_api_call_log" (
                                                                 "hengnao_api_call_log_id" int8 NOT NULL,
                                                                 "hengnao_api_path" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                 "req_body" text COLLATE "pg_catalog"."default",
                                                                 "rsp_body" text COLLATE "pg_catalog"."default",
                                                                 "req_start_time" timestamp(6),
    "rsp_end_time" timestamp(6),
    "cost_time" int8,
    "rsp_code" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    "hengnao_api_desc" text COLLATE "pg_catalog"."default",
    CONSTRAINT "t_hengnao_api_call_log_pkey" PRIMARY KEY ("hengnao_api_call_log_id")
    )
;

ALTER TABLE "public"."t_hengnao_api_call_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."hengnao_api_call_log_id" IS '恒脑接口调用记录主键ID';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."hengnao_api_path" IS '恒脑接口地址';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."req_body" IS '请求报文';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."rsp_body" IS '响应报文';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."req_start_time" IS '请求开始时间';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."rsp_end_time" IS '响应结束时间';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."cost_time" IS '响应耗时';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."rsp_code" IS '响应码';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON COLUMN "public"."t_hengnao_api_call_log"."hengnao_api_desc" IS '恒脑接口描述';

COMMENT ON TABLE "public"."t_hengnao_api_call_log" IS '恒脑接口调用记录表';
-- ----------------------------
-- 恒脑接口调用记录表结束
-- ----------------------------
