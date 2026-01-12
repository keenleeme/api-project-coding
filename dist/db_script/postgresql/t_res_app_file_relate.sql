
-- ----------------------------
-- 应用和文件的关联关系开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_file_relate"
(
    "id"          int8         NOT NULL,
    "app_id"      int8         NOT NULL,
    "file_res_id" int8         NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted"     int2         NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_app_file_relate_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "uk_res_app_file" UNIQUE ("app_id", "file_res_id")
    )
;

ALTER TABLE "public"."t_res_app_file_relate"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_file_res_id" ON "public"."t_res_app_file_relate" USING btree (
    "file_res_id"
    "pg_catalog"."int8_ops"
    ASC
    NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_app_file_relate"."id" IS '应用与文件关联关系主键ID';

COMMENT ON COLUMN "public"."t_res_app_file_relate"."app_id" IS '应用ID';

COMMENT ON COLUMN "public"."t_res_app_file_relate"."file_res_id" IS '文件资源ID';

COMMENT ON COLUMN "public"."t_res_app_file_relate"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app_file_relate"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_app_file_relate"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_res_app_file" ON "public"."t_res_app_file_relate" IS '应用ID和文件ID关系唯一索引';

COMMENT ON TABLE "public"."t_res_app_file_relate" IS '应用和文件的关联关系';

COMMENT ON INDEX "public"."idx_file_res_id" IS '文件ID查询索引';
-- ----------------------------
-- 应用和文件的关联关系结束
-- ----------------------------
