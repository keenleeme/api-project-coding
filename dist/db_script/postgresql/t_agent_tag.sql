
-- ----------------------------
-- Agent标签表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_agent_tag"
(
    "agent_tag_id"   int8                                NOT NULL,
    "agent_tag_name" text COLLATE "pg_catalog"."default" NOT NULL,
    "create_time"    timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"    timestamp(6),
    "deleted"        int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_agent_tag_pkey" PRIMARY KEY ("agent_tag_id"),
    CONSTRAINT "uk_agent_tag_name" UNIQUE ("agent_tag_name")
    )
;

ALTER TABLE "public"."t_agent_tag"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_agent_tag"."agent_tag_id" IS 'Agent标签ID';

COMMENT ON COLUMN "public"."t_agent_tag"."agent_tag_name" IS 'Agent标签名称';

COMMENT ON COLUMN "public"."t_agent_tag"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_agent_tag"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_agent_tag"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_agent_tag_name" ON "public"."t_agent_tag" IS 'Agent标签名称唯一键';

COMMENT ON TABLE "public"."t_agent_tag" IS 'Agent标签';
-- ----------------------------
-- Agent标签表结束
-- ----------------------------

