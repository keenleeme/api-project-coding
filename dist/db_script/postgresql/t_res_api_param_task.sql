
-- ----------------------------
-- API资源参数化任务表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_api_param_task" (
                                                               "api_param_task_id" int8 NOT NULL,
                                                               "api_id" int8,
                                                               "app_id" int8,
                                                               "api_path" text COLLATE "pg_catalog"."default",
                                                               "api_method" text COLLATE "pg_catalog"."default",
                                                               "api_path_segments" text COLLATE "pg_catalog"."default",
                                                               "old_api_param_config" jsonb DEFAULT '{}'::jsonb,
                                                               "new_api_param_config" jsonb DEFAULT '{}'::jsonb,
                                                               "api_param_result_detail" text COLLATE "pg_catalog"."default",
                                                               "api_param_status" text COLLATE "pg_catalog"."default",
                                                               "api_param_submit_time" timestamp(6) DEFAULT now(),
    "api_param_run_duration" int8,
    "api_param_run_start_time" timestamp(6),
    "api_param_run_end_time" timestamp(6),
    "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_api_param_task_pk" PRIMARY KEY ("api_param_task_id")
    );

ALTER TABLE "public"."t_res_api_param_task"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_task_id" IS 'API参数化任务主键ID';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_id" IS 'API资源ID';
COMMENT ON COLUMN "public"."t_res_api_param_task"."app_id" IS '应用ID';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_path" IS 'API路径';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_method" IS 'API请求方法';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_path_segments" IS 'API路径分段';
COMMENT ON COLUMN "public"."t_res_api_param_task"."old_api_param_config" IS '旧API参数配置';
COMMENT ON COLUMN "public"."t_res_api_param_task"."new_api_param_config" IS '新API参数配置';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_result_detail" IS '参数化结果详情';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_status" IS '参数化任务状态:待执行-toBeExecuted 执行中-executing  执行完成-executionCompleted 执行失败-executionFailed';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_submit_time" IS '提交时间';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_run_duration" IS '运行时长(毫秒)';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_run_start_time" IS '运行开始时间';
COMMENT ON COLUMN "public"."t_res_api_param_task"."api_param_run_end_time" IS '运行结束时间';
COMMENT ON COLUMN "public"."t_res_api_param_task"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."t_res_api_param_task"."update_time" IS '修改时间';
COMMENT ON COLUMN "public"."t_res_api_param_task"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_api_param_task" IS 'API资源参数化任务表';
-- ----------------------------
-- API资源参数化任务表结束
-- ----------------------------
