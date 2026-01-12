
-- ----------------------------
-- 过滤规则表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_filter_rule"
(
    "filter_rule_id"                int8                                NOT NULL,
    "filter_rule_name"              text COLLATE "pg_catalog"."default" NOT NULL,
    "filter_rule_comment"           text COLLATE "pg_catalog"."default",
    "filter_rule_status"            int4                                         DEFAULT 1,
    "proto_app"                     text COLLATE "pg_catalog"."default",
    "filter_rule_class"             text COLLATE "pg_catalog"."default",
    "filter_rule_config"            jsonb,
    "filter_rule_config_expression" text COLLATE "pg_catalog"."default",
    "filter_rule_source"            text COLLATE "pg_catalog"."default"          DEFAULT 'user'::text,
    "filter_rule_type"              text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'aas'::text,
    "create_time"                   timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                   timestamp(6),
    "deleted"                       int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_filter_rule_pkey" PRIMARY KEY ("filter_rule_id"),
    CONSTRAINT "uk_filter_name" UNIQUE ("filter_rule_name", "filter_rule_class")
    )
;

ALTER TABLE "public"."t_filter_rule"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_filter_rule_class" ON "public"."t_filter_rule" USING btree (
    "filter_rule_class"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops" ASC
    NULLS LAST
    );

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_id" IS '过滤规则ID';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_name" IS '过滤规则名称';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_comment" IS '过滤规则备注说明';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_status" IS '过滤规则状态：1启用，0禁用';

COMMENT ON COLUMN "public"."t_filter_rule"."proto_app" IS '过滤规则生效的应用层协议';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_class" IS '过滤规则分类：black黑名单，white白名单';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_config" IS '过滤规则配置信息，JSON数组，数组中每个对象根据过滤方式不同而有不同的结构';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_config_expression" IS '过滤规则配置信息中的条件关系表达式';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_source" IS '过滤规则来源：system系统内置，user用户添加';

COMMENT ON COLUMN "public"."t_filter_rule"."filter_rule_type" IS '过滤规则类型：aas，dataEye 默认 aas';

COMMENT ON COLUMN "public"."t_filter_rule"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_filter_rule"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_filter_rule"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_filter_name" ON "public"."t_filter_rule" IS '相同分类中的过滤规则名称唯一';

COMMENT ON TABLE "public"."t_filter_rule" IS '过滤规则（黑白名单）';

COMMENT ON INDEX "public"."idx_filter_rule_class" IS '过滤规则动作查询索引';
-- ----------------------------
-- 过滤规则表结束
-- ----------------------------
