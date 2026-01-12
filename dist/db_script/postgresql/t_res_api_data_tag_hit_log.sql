
-- ----------------------------
-- API资源数据标签命中记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_api_data_tag_hit_log" (
    "res_api_data_tag_hit_log_id" int8 NOT NULL,
    "api_id" int8 NOT NULL,
    "res_api_data_tag_hit_detail" text COLLATE "pg_catalog"."default" NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "delete" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_api_data_tag_hit_log_pkey" PRIMARY KEY ("res_api_data_tag_hit_log_id")
    )
;

ALTER TABLE "public"."t_res_api_data_tag_hit_log"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "idx_api_id" ON "public"."t_res_api_data_tag_hit_log" USING btree (
    "api_id" "pg_catalog"."int8_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."res_api_data_tag_hit_log_id" IS 'API资源数据标签命中记录ID';

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."api_id" IS 'API资源ID';

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."res_api_data_tag_hit_detail" IS 'API资源数据标签命中详情';

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api_data_tag_hit_log"."delete" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_res_api_data_tag_hit_log" IS 'API资源数据标签命中记录';

COMMENT ON INDEX "public"."idx_api_id" IS 'API ID 唯一索引';
-- ----------------------------
-- API资源数据标签命中记录表结束
-- ----------------------------
