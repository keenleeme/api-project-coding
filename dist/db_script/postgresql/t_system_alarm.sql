
-- ----------------------------
-- 系统告警表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_system_alarm"
(
    "system_alarm_id"          int8         NOT NULL,
    "system_alarm_time"        timestamp(6) NOT NULL,
    "system_alarm_from_host"   text COLLATE "pg_catalog"."default",
    "system_alarm_instance_id" text COLLATE "pg_catalog"."default",
    "system_alarm_component"   text COLLATE "pg_catalog"."default",
    "system_alarm_desc"        text COLLATE "pg_catalog"."default",
    "system_alarm_level"       int4,
    "system_alarm_type"        int4,
    "system_alarm_check"       int2                  DEFAULT 0,
    "system_alarm_check_desc"  text COLLATE "pg_catalog"."default",
    "system_alarm_a1"          int8,
    "system_alarm_a2"          int8,
    "system_alarm_a3"          int8,
    "system_alarm_s1"          text COLLATE "pg_catalog"."default",
    "system_alarm_s2"          text COLLATE "pg_catalog"."default",
    "system_alarm_s3"          text COLLATE "pg_catalog"."default",
    "create_time"              timestamp(6) NOT NULL DEFAULT now(),
    "update_time"              timestamp(6),
    "deleted"                  int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_system_alarm_pkey" PRIMARY KEY ("system_alarm_id")
    )
;

ALTER TABLE "public"."t_system_alarm"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_system_alarm_time" ON "public"."t_system_alarm" USING btree (
    "system_alarm_time"
    "pg_catalog"."timestamp_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_id" IS '系统告警主键ID';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_time" IS '系统告警发生时间';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_from_host" IS '系统告警来源主机';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_instance_id" IS '系统告警的节点实例ID';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_component" IS '产生系统告警的组件名称';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_desc" IS '系统告警详情';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_level" IS '系统告警等级：1低风险，2中风险，3高风险';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_type" IS '系统告警类型：1通信日志，2异常日志';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_check" IS '系统告警是否被确认：0未被确认，1已被确认';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_check_desc" IS '系统告警确认备注';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_a1" IS '系统告警扩展字段a1';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_a2" IS '系统告警扩展字段a2';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_a3" IS '系统告警扩展字段a3';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_s1" IS '系统告警扩展字段s1';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_s2" IS '系统告警扩展字段s2';

COMMENT ON COLUMN "public"."t_system_alarm"."system_alarm_s3" IS '系统告警扩展字段s3';

COMMENT ON COLUMN "public"."t_system_alarm"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_system_alarm"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_system_alarm"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_system_alarm" IS '系统告警';

COMMENT ON INDEX "public"."idx_system_alarm_time" IS '系统告警发生时间索引';
-- ----------------------------
-- 系统告警表结束
-- ----------------------------
