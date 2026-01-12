
-- ----------------------------
-- APP资源合并任务表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_merge_task" (
    "app_merge_task_id" int8 NOT NULL,
    "app_merge_task_config" text COLLATE "pg_catalog"."default",
    "app_merge_result_detail" text COLLATE "pg_catalog"."default",
    "app_merge_status" text COLLATE "pg_catalog"."default",
    "app_merge_submit_time" timestamp(6) DEFAULT now(),
    "app_merge_run_duration" int8,
    "app_merge_run_start_time" timestamp(6),
    "app_merge_run_end_time" timestamp(6),
    "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_app_merge_task_pk" PRIMARY KEY ("app_merge_task_id")
    );

ALTER TABLE "public"."t_res_app_merge_task"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_task_id" IS 'APP合并任务主键ID';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_task_config" IS 'APP合并任务配置';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_result_detail" IS '合并结果详情';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_status" IS '合并任务状态:待执行-toBeExecuted 执行中-executing  执行完成-executionCompleted 执行失败-executionFailed';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_submit_time" IS '提交时间';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_run_duration" IS '运行时长(毫秒)';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_run_start_time" IS '运行开始时间';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."app_merge_run_end_time" IS '运行结束时间';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."update_time" IS '修改时间';
COMMENT ON COLUMN "public"."t_res_app_merge_task"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_app_merge_task" IS 'APP资源合并任务表';
-- ----------------------------
-- APP资源合并任务表结束
-- ----------------------------
