-- ----------------------------
-- Agent与标签关联关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_agent_tag_relation"
(
    "id"           int8         NOT NULL,
    "agent_id"     int8         NOT NULL,
    "agent_tag_id" int8         NOT NULL,
    "create_time"  timestamp(6) NOT NULL DEFAULT now(),
    "update_time"  timestamp(6),
    "deleted"      int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_agent_tag_relation_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_agent_id_tag_id" UNIQUE ("agent_id", "agent_tag_id")
    )
;

ALTER TABLE "public"."t_agent_tag_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_agent_tag_relation"."id" IS '关系主键ID';

COMMENT ON COLUMN "public"."t_agent_tag_relation"."agent_id" IS 'Agent的ID';

COMMENT ON COLUMN "public"."t_agent_tag_relation"."agent_tag_id" IS 'Agent标签ID';

COMMENT ON COLUMN "public"."t_agent_tag_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_agent_tag_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_agent_tag_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_agent_id_tag_id" ON "public"."t_agent_tag_relation" IS 'Agent与标签唯一键';

COMMENT ON TABLE "public"."t_agent_tag_relation" IS 'Agent与标签关联关系';
-- ----------------------------
-- Agent与标签关联关系表结束
-- ----------------------------
