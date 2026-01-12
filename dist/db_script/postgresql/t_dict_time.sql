
-- ----------------------------
-- 时间字典表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_dict_time"
(
    "time_dict_id"         int8                                NOT NULL,
    "time_dict_name"       text COLLATE "pg_catalog"."default" NOT NULL,
    "time_dict_comment"    text COLLATE "pg_catalog"."default",
    "time_dict_expression" text COLLATE "pg_catalog"."default" NOT NULL,
    "time_dict_source"     text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::character varying,
    "create_time"          timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"          timestamp(6),
    "deleted"              int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_dict_time_pkey" PRIMARY KEY ("time_dict_id"),
    CONSTRAINT "uk_time_dict_name" UNIQUE ("time_dict_name")
    )
;

ALTER TABLE "public"."t_dict_time"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_dict_time"."time_dict_id" IS '时间字典主键ID';

COMMENT ON COLUMN "public"."t_dict_time"."time_dict_name" IS '时间字典名称';

COMMENT ON COLUMN "public"."t_dict_time"."time_dict_comment" IS '时间字典备注说明';

COMMENT ON COLUMN "public"."t_dict_time"."time_dict_expression" IS '时间字典表达式';

COMMENT ON COLUMN "public"."t_dict_time"."time_dict_source" IS '时间字典来源：system系统内置，user用户添加';

COMMENT ON COLUMN "public"."t_dict_time"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_dict_time"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_dict_time"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_time_dict_name" ON "public"."t_dict_time" IS '时间字典名称唯一索引';

COMMENT ON TABLE "public"."t_dict_time" IS '时间字典';
-- ----------------------------
-- 时间字典表结束
-- ----------------------------
