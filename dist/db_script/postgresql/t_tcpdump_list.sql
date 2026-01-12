
-- ----------------------------
-- tcpdump抓包任务表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_tcpdump_list" (
                                                         "id" int8 NOT NULL,
                                                         "file_name" text COLLATE "pg_catalog"."default",
                                                         "md5" text COLLATE "pg_catalog"."default",
                                                         "status" int2,
                                                         "size" text COLLATE "pg_catalog"."default",
                                                         "network_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                         "filter_string" text COLLATE "pg_catalog"."default",
                                                         "max_tcpdump_time" int8 NOT NULL,
                                                         "max_tcpdump_file_size" int8 NOT NULL,
                                                         "start_time" timestamp(6),
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_tcpdump_list_pkey" PRIMARY KEY ("id")
    )
;

ALTER TABLE "public"."t_tcpdump_list"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_tcpdump_list"."id" IS '主键ID';

COMMENT ON COLUMN "public"."t_tcpdump_list"."file_name" IS '文件名';

COMMENT ON COLUMN "public"."t_tcpdump_list"."md5" IS 'MD5';

COMMENT ON COLUMN "public"."t_tcpdump_list"."status" IS '状态';

COMMENT ON COLUMN "public"."t_tcpdump_list"."size" IS '文件大小';

COMMENT ON COLUMN "public"."t_tcpdump_list"."network_name" IS '抓包网口名称';

COMMENT ON COLUMN "public"."t_tcpdump_list"."filter_string" IS '抓包过滤串';

COMMENT ON COLUMN "public"."t_tcpdump_list"."max_tcpdump_time" IS '最大抓包时间';

COMMENT ON COLUMN "public"."t_tcpdump_list"."max_tcpdump_file_size" IS '最大抓包文件大小';

COMMENT ON COLUMN "public"."t_tcpdump_list"."start_time" IS '抓包开始时间';

COMMENT ON COLUMN "public"."t_tcpdump_list"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_tcpdump_list"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_tcpdump_list"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_tcpdump_list" IS 'tcpdump抓包任务表';
-- ----------------------------
-- tcpdump抓包任务表结束
-- ----------------------------