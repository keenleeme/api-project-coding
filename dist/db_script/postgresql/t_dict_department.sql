
-- ----------------------------
-- 部门组织字典表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_dict_department"
(
    "department_id"        int8                                NOT NULL,
    "department_name"      text COLLATE "pg_catalog"."default" NOT NULL,
    "department_parent_id" int8,
    "department_source"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::character varying,
    "create_time"          timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"          timestamp(6),
    "deleted"              int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_dict_department_pkey" PRIMARY KEY ("department_id"),
    CONSTRAINT "uk_department_name_pid" UNIQUE ("department_name", "department_parent_id")
    )
;

ALTER TABLE "public"."t_dict_department"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_department_pid" ON "public"."t_dict_department" USING btree (
    "department_parent_id"
    "pg_catalog"."int8_ops" ASC
    NULLS LAST
    );

COMMENT ON COLUMN "public"."t_dict_department"."department_id" IS '部门组织主键ID';

COMMENT ON COLUMN "public"."t_dict_department"."department_name" IS '部门组织名称';

COMMENT ON COLUMN "public"."t_dict_department"."department_parent_id" IS '部门组织父级ID';

COMMENT ON COLUMN "public"."t_dict_department"."department_source" IS '部门组织数据来源：user用户添加';

COMMENT ON COLUMN "public"."t_dict_department"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_dict_department"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_dict_department"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_department_name_pid" ON "public"."t_dict_department" IS '同一个子部门中名称唯一';

COMMENT ON TABLE "public"."t_dict_department" IS '部门组织字典';

COMMENT ON INDEX "public"."idx_department_pid" IS '部门组织的父级ID查询索引';
-- ----------------------------
-- 部门组织字典表结束
-- ----------------------------
