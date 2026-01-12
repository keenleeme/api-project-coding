-- ----------------------------
-- IP字典表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_dict_ip"
(
    "ip_dict_id"         int8                                NOT NULL,
    "ip_dict_name"       text COLLATE "pg_catalog"."default" NOT NULL,
    "ip_dict_name_en"    text COLLATE "pg_catalog"."default",
    "ip_dict_comment"    text COLLATE "pg_catalog"."default",
    "ip_dict_comment_en" text COLLATE "pg_catalog"."default",
    "ip_dict_status"     text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
    "ip_dict_expression" text COLLATE "pg_catalog"."default" NOT NULL,
    "ip_dict_source"     text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::character varying,
    "ip_dict_region_name" text COLLATE "pg_catalog"."default",
    "create_time"        timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"        timestamp(6),
    "deleted"            int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_dict_ip_pkey" PRIMARY KEY ("ip_dict_id"),
    CONSTRAINT "ul_ip_dict_name" UNIQUE ("ip_dict_name")
    )
;

ALTER TABLE "public"."t_dict_ip"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_id" IS 'IP字典主键ID';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_name" IS 'IP字典名称';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_name_en" IS 'IP字典名称英文（仅供内置字典使用）';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_comment" IS 'IP字典备注说明';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_comment_en" IS 'IP字典备注说明英文（仅供内置字典使用）';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_status" IS 'IP字典状态：enable启用，disable停用';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_expression" IS 'IP字典表达式';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_source" IS 'IP字典来源：system系统内置，user用户添加';

COMMENT ON COLUMN "public"."t_dict_ip"."ip_dict_region_name" IS 'IP字典指定地域名称';

COMMENT ON COLUMN "public"."t_dict_ip"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_dict_ip"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_dict_ip"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "ul_ip_dict_name" ON "public"."t_dict_ip" IS 'IP字典名称唯一索引';

COMMENT ON TABLE "public"."t_dict_ip" IS 'IP字典';
-- ----------------------------
-- IP字典表结束
-- ----------------------------
