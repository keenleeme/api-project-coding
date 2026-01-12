
-- ----------------------------
-- Agent开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_agent"
(
    "agent_id"                int8                                NOT NULL,
    "agent_ip"                text COLLATE "pg_catalog"."default" NOT NULL,
    "agent_config"            text COLLATE "pg_catalog"."default",
    "agent_client_state"      text COLLATE "pg_catalog"."default",
    "agent_state_cmd"         text COLLATE "pg_catalog"."default",
    "agent_upgrade_state"     text COLLATE "pg_catalog"."default",
    "agent_version"           text COLLATE "pg_catalog"."default",
    "agent_system_type"       text COLLATE "pg_catalog"."default",
    "agent_self_check_result" text COLLATE "pg_catalog"."default",
    "agent_last_control_time" timestamp(6),
    "create_time"             timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"             timestamp(6),
    "deleted"                 int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_agent_pkey" PRIMARY KEY ("agent_id"),
    CONSTRAINT "uk_agent_ip" UNIQUE ("agent_ip")
    )
;

ALTER TABLE "public"."t_agent"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_agent"."agent_id" IS 'agent的ID';

COMMENT ON COLUMN "public"."t_agent"."agent_ip" IS 'agent的IP';

COMMENT ON COLUMN "public"."t_agent"."agent_config" IS 'agent的配置文件内容';

COMMENT ON COLUMN "public"."t_agent"."agent_client_state" IS 'agent客户端的状态';

COMMENT ON COLUMN "public"."t_agent"."agent_state_cmd" IS 'agent服务端下发的状态命令';

COMMENT ON COLUMN "public"."t_agent"."agent_upgrade_state" IS 'agent升级状态';

COMMENT ON COLUMN "public"."t_agent"."agent_version" IS 'agent版本号';

COMMENT ON COLUMN "public"."t_agent"."agent_system_type" IS 'agent客户端操作系统类型';

COMMENT ON COLUMN "public"."t_agent"."agent_self_check_result" IS 'agent最后一次自检结果';

COMMENT ON COLUMN "public"."t_agent"."agent_last_control_time" IS 'agent最后一次控制命令下发时间';

COMMENT ON COLUMN "public"."t_agent"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_agent"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_agent"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_agent_ip" ON "public"."t_agent" IS 'agent IP 唯一键';

COMMENT ON TABLE "public"."t_agent" IS 'Agent 记录';
-- ----------------------------
-- Agent结束
-- ----------------------------
