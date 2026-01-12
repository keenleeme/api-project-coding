-- ----------------------------
-- 人员与部门组织的关联关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_person_department_relation"
(
    "id"            int8         NOT NULL,
    "person_id"     int8         NOT NULL,
    "department_id" int8         NOT NULL,
    "create_time"   timestamp(6) NOT NULL DEFAULT now(),
    "update_time"   timestamp(6),
    "deleted"       int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_person_department_relation_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_person_department_id" UNIQUE ("person_id", "department_id")
    )
;

ALTER TABLE "public"."t_person_department_relation"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_department_id" ON "public"."t_person_department_relation" USING btree (
    "department_id"
    "pg_catalog"."int8_ops"
    ASC
    NULLS LAST
    );

COMMENT ON COLUMN "public"."t_person_department_relation"."id" IS '人员与部门组织';

COMMENT ON COLUMN "public"."t_person_department_relation"."person_id" IS '人员信息主键ID，即t_dict_person表的person_id';

COMMENT ON COLUMN "public"."t_person_department_relation"."department_id" IS '部门组织主键ID，即t_dict_department表的department_id';

COMMENT ON COLUMN "public"."t_person_department_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_person_department_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_person_department_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_person_department_id" ON "public"."t_person_department_relation" IS '人员ID和部门组织ID唯一键';

COMMENT ON TABLE "public"."t_person_department_relation" IS '人员与部门组织的关联关系';

COMMENT ON INDEX "public"."idx_department_id" IS '部门组织ID查询索引';
-- ----------------------------
-- 人员与部门组织的关联关系表结束
-- ----------------------------
