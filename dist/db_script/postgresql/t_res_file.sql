
-- ----------------------------
-- 文件资源开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_file"
(
    "file_res_id"         int8                                NOT NULL,
    "file_name"           text COLLATE "pg_catalog"."default" NOT NULL,
    "file_checksum"       text COLLATE "pg_catalog"."default",
    "file_type"           text COLLATE "pg_catalog"."default",
    "file_size"           int8,
    "file_path"           text COLLATE "pg_catalog"."default",
    "discover_time"       timestamp(6)                        NOT NULL DEFAULT now(),
    "data_tag_name"    text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
    "last_active_time"    timestamp(6),
    "file_upload_count"   int8,
    "file_download_count" int8,
    "is_depart_frontier" int2 NOT NULL DEFAULT 0,
    "is_depart_security_domain" int2 NOT NULL DEFAULT 0,
    "create_time"         timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"         timestamp(6),
    "deleted"             int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_res_file_pkey" PRIMARY KEY ("file_res_id"),
    CONSTRAINT "uk_file_checksum_name" UNIQUE ("file_checksum", "file_name")
    )
;

ALTER TABLE "public"."t_res_file"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_file"."file_res_id" IS '文件资源ID';

COMMENT ON COLUMN "public"."t_res_file"."file_name" IS '文件名称';

COMMENT ON COLUMN "public"."t_res_file"."file_checksum" IS '文件校验和';

COMMENT ON COLUMN "public"."t_res_file"."file_type" IS '文件类型';

COMMENT ON COLUMN "public"."t_res_file"."file_size" IS '文件大小';

COMMENT ON COLUMN "public"."t_res_file"."file_path" IS '文件路径';

COMMENT ON COLUMN "public"."t_res_file"."discover_time" IS '发现时间';

COMMENT ON COLUMN "public"."t_res_file"."data_tag_name" IS '文件包含的数据标签列表，多个标签用逗号隔开';

COMMENT ON COLUMN "public"."t_res_file"."last_active_time" IS '最近活跃时间';

COMMENT ON COLUMN "public"."t_res_file"."file_upload_count" IS '文件上传次数';

COMMENT ON COLUMN "public"."t_res_file"."file_download_count" IS '文件下载次数';

COMMENT ON COLUMN "public"."t_res_file"."is_depart_frontier" IS '是否出境(0-未出境 1-出境)';

COMMENT ON COLUMN "public"."t_res_file"."is_depart_security_domain" IS '是否出域(0-未出域 1-出域)';

COMMENT ON COLUMN "public"."t_res_file"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_file"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_file"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_file_checksum_name" ON "public"."t_res_file" IS '相同的文件校验和与文件名称唯一键';

COMMENT ON TABLE "public"."t_res_file" IS '文件资源';
-- ----------------------------
-- 文件资源结束
-- ----------------------------
