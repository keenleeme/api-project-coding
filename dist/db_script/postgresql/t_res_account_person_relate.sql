-- ----------------------------
-- 账号资源与人员关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_account_person_relate"
(
    "id"          int8         NOT NULL,
    "account_id"  int8         NOT NULL,
    "person_id"   int8         NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted"     int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_account_person_relate_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_account_person_rela" UNIQUE ("account_id", "person_id")
    )
;

ALTER TABLE "public"."t_res_account_person_relate"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_account_person_id" ON "public"."t_res_account_person_relate" USING btree (
    "person_id"
    "pg_catalog"."int8_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_account_person_relate"."id" IS '账号与人员关联关系主键ID';

COMMENT ON COLUMN "public"."t_res_account_person_relate"."account_id" IS '账号资源ID';

COMMENT ON COLUMN "public"."t_res_account_person_relate"."person_id" IS '人员信息主键ID';

COMMENT ON COLUMN "public"."t_res_account_person_relate"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_account_person_relate"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_account_person_relate"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_account_person_rela" ON "public"."t_res_account_person_relate" IS '账号与人员关系唯一键';

COMMENT ON TABLE "public"."t_res_account_person_relate" IS '账号与人员信息关系';

COMMENT ON INDEX "public"."idx_account_person_id" IS '账号与人员关系中的人员查询索引';
-- ----------------------------
-- 账号资源与人员关系表结束
-- ----------------------------
