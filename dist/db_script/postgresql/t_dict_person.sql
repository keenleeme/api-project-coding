
-- ----------------------------
-- 人员信息字典表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_dict_person"
(
    "person_id"      int8                                NOT NULL,
    "person_name"    text COLLATE "pg_catalog"."default" NOT NULL,
    "person_account" text COLLATE "pg_catalog"."default",
    "person_ip"      text COLLATE "pg_catalog"."default",
    "person_comment" text COLLATE "pg_catalog"."default",
    "person_source"  text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::character varying,
    "create_time"    timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"    timestamp(6),
    "deleted"        int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_dict_person_pkey" PRIMARY KEY ("person_id")
    )
;

ALTER TABLE "public"."t_dict_person"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_dict_person"."person_id" IS '人员信息主键ID';

COMMENT ON COLUMN "public"."t_dict_person"."person_name" IS '人员姓名';

COMMENT ON COLUMN "public"."t_dict_person"."person_account" IS '人员业务系统账号';

COMMENT ON COLUMN "public"."t_dict_person"."person_ip" IS '人员常用IP';

COMMENT ON COLUMN "public"."t_dict_person"."person_comment" IS '人员注释说明';

COMMENT ON COLUMN "public"."t_dict_person"."person_source" IS '人员数据来源：user用户添加';

COMMENT ON COLUMN "public"."t_dict_person"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_dict_person"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_dict_person"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_dict_person" IS '人员信息字典';
-- ----------------------------
-- 人员信息字典表结束
-- ----------------------------
