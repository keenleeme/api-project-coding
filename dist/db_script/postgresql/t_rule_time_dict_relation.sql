
-- ----------------------------
-- 规则与时间字典关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_rule_time_dict_relation"
(
    "id"           int8         NOT NULL,
    "rule_id"      int8         NOT NULL,
    "time_dict_id" int8         NOT NULL,
    "create_time"  timestamp(6) NOT NULL DEFAULT now(),
    "update_time"  timestamp(6),
    "deleted"      int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_rule_time_dict_relation_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_rule_time_dict" UNIQUE ("rule_id", "time_dict_id")
    )
;

ALTER TABLE "public"."t_rule_time_dict_relation"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_time_dict_id_rela" ON "public"."t_rule_time_dict_relation" USING btree (
    "time_dict_id"
    "pg_catalog"."int8_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."id" IS '规则与时间字典关系主键ID';

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."rule_id" IS '规则主键ID';

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."time_dict_id" IS '时间字典主键ID';

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_rule_time_dict_relation"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_rule_time_dict" ON "public"."t_rule_time_dict_relation" IS '规则与时间字典ID关系唯一键';

COMMENT ON TABLE "public"."t_rule_time_dict_relation" IS '规则与时间组关系';

COMMENT ON INDEX "public"."idx_time_dict_id_rela" IS '时间组ID关系查询索引';
-- ----------------------------
-- 规则与时间字典关系表结束
-- ----------------------------
