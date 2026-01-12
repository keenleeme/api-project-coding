-- ----------------------------
-- 应用哈希值与应用ID的管理关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_hash_key_relation" (
  "app_id" int8 NOT NULL,
  "hash_key" int8 NOT NULL,
  "raw_key" text,
  "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0
    )
;

ALTER TABLE "public"."t_res_app_hash_key_relation"
    OWNER TO "postgres";

CREATE UNIQUE INDEX "uk_app_id_hash_key" ON "public"."t_res_app_hash_key_relation" USING btree (
    "app_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
    "hash_key" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."app_id" IS '应用ID';

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."hash_key" IS '应用哈希值';

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."raw_key" IS '原始键值';

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."update_time" IS '	修改时间';

COMMENT ON COLUMN "public"."t_res_app_hash_key_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_app_hash_key_relation" IS '应用哈希值与应用ID的管理关系表';

COMMENT ON INDEX "public"."uk_app_id_hash_key" IS '应用Hash Key唯一键';
-- ----------------------------
-- 应用哈希值与应用ID的管理关系表结束
-- ----------------------------
