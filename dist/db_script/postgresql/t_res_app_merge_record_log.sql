
-- ----------------------------
-- 应用合并记录表结束
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_merge_record_log"
(
    "res_app_merge_record_log_id" int8                                NOT NULL,
    "src_app_id"                 int8 NOT NULL,
    "target_app_id"              int8 NOT NULL,
    "app_merge_event_id"         int8 NOT NULL,
    "app_merge_time"              timestamp(6),
    "create_time"                 timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                 timestamp(6),
    "deleted"                     int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_app_merge_record_log_pkey" PRIMARY KEY ("res_app_merge_record_log_id")
    );

ALTER TABLE "public"."t_res_app_merge_record_log"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."res_app_merge_record_log_id" IS '应用合并记录日志主键Id';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."src_app_id" IS '合并来源应用主键ID';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."target_app_id" IS '合并后应用主键ID';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."app_merge_event_id" IS '应用合并事件标识';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."app_merge_time" IS '应用合并时间';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_app_merge_record_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_app_merge_record_log" IS '应用合并记录';
-- ----------------------------
-- 应用合并记录表结束
-- ----------------------------
