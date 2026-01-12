
-- ----------------------------
-- 敏感数据掩码表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_sensitive_shield" (
                                                             "sensitive_shield_id" int8 NOT NULL,
                                                             "sensitive_shield_regex" text COLLATE "pg_catalog"."default",
                                                             "sensitive_shield_locate" int8 DEFAULT NULL,
                                                             "sensitive_shield_len" int8 DEFAULT NULL,
                                                             "sensitive_shield_name" text COLLATE "pg_catalog"."default" DEFAULT NULL,
                                                             "sensitive_shield_name_en" text COLLATE "pg_catalog"."default" DEFAULT NULL,
                                                             "sensitive_shield_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'disable'::text,
                                                             "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_sensitive_shield_pk" PRIMARY KEY ("sensitive_shield_id")
    );

ALTER TABLE "public"."t_sensitive_shield"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_id" IS '敏感数据掩码主键ID';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_regex" IS '敏感数据对应正则表达式';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_locate" IS '敏感数据开始屏蔽位置';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_len" IS '敏感数据屏蔽长度';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_name" IS '敏感数据掩码名称';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_name_en" IS '敏感数据掩码名称(英文)';

COMMENT ON COLUMN "public"."t_sensitive_shield"."sensitive_shield_status" IS '敏感数据掩码状态：disable 禁用 enable 启用';

COMMENT ON COLUMN "public"."t_sensitive_shield"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_sensitive_shield"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_sensitive_shield"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_sensitive_shield" IS '敏感数据掩码表';
-- ----------------------------
-- 敏感数据掩码表结束
-- ----------------------------
