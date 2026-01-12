-- ----------------------------
-- 定时任务日志记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_schedule_job_log" (
                                                             "schedule_job_log_id" int8 NOT NULL,
                                                             "schedule_job_id" int8 NOT NULL,
                                                             "schedule_job_bean_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                             "schedule_job_log_operate_class" text COLLATE "pg_catalog"."default" NOT NULL,
                                                             "schedule_job_exec_result" int2 NOT NULL,
                                                             "schedule_job_exec_detail" text COLLATE "pg_catalog"."default" DEFAULT ''::text,
                                                             "schedule_job_exec_start_time" timestamp(6) NOT NULL,
    "schedule_job_exec_end_time" timestamp(6) NOT NULL,
    "schedule_job_exec_millis" int8 NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6) NOT NULL,
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_schedule_job_log_pk" PRIMARY KEY ("schedule_job_log_id")
    )
;

ALTER TABLE "public"."t_schedule_job_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_log_id" IS '定时任务日志记录主键ID';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_id" IS '定时任务主键ID';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_bean_name" IS '定时任务spring bean名称';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_log_operate_class" IS '定时任务日志操作类型：新增create、启动start、停止stop、重启restart、更新update、删除delete、执行exec';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_exec_result" IS '定时任务执行结果: 0-失败 1-成功';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_exec_detail" IS '定时任务执行详情';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_exec_start_time" IS '定时任务执行开始时间';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_exec_end_time" IS '定时任务执行结束时间';

COMMENT ON COLUMN "public"."t_schedule_job_log"."schedule_job_exec_millis" IS '定时任务执行消耗时间(毫秒)';

COMMENT ON COLUMN "public"."t_schedule_job_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_schedule_job_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_schedule_job_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_schedule_job_log" IS '定时任务日志记录表';
-- ----------------------------
-- 定时任务日志记录表结束
-- ----------------------------
