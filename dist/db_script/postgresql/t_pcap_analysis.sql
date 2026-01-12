
-- ----------------------------
-- PCAP分析表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_pcap_analysis" (
    "pcap_analysis_id" int8 NOT NULL,
    "pcap_analysis_file_name" text COLLATE "pg_catalog"."default",
    "pcap_analysis_file_path" text COLLATE "pg_catalog"."default",
    "pcap_analysis_file_size_byte" int8 NOT NULL,
    "pcap_analysis_playback_network_port" text COLLATE "pg_catalog"."default",
    "pcap_analysis_command_config" jsonb DEFAULT '{}'::jsonb,
    "pcap_analysis_upload_time" timestamp(6) DEFAULT now(),
    "pcap_analysis_status" text COLLATE "pg_catalog"."default",
    "pcap_analysis_last_analysis_time" timestamp(6),
    "pcap_analysis_exec_detail" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_pcap_analysis_pk" PRIMARY KEY ("pcap_analysis_id")
    );

ALTER TABLE "public"."t_pcap_analysis"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_id" IS 'PCAP分析主键ID';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_file_name" IS '文件名称';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_file_path" IS '文件路径';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_file_size_byte" IS '文件大小(byte)';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_playback_network_port" IS '回放网口';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_command_config" IS '分析命令配置';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_upload_time" IS '上传时间';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_status" IS '状态:待分析-toBeAnalyzed 分析中-analyzing  分析完成-analysisCompleted 分析失败-analysisFailed';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_last_analysis_time" IS '最近分析时间';

COMMENT ON COLUMN "public"."t_pcap_analysis"."pcap_analysis_exec_detail" IS '执行详情';

COMMENT ON COLUMN "public"."t_pcap_analysis"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_pcap_analysis"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_pcap_analysis"."deleted" IS '是否被删除，0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_pcap_analysis" IS 'PCAP分析表';
-- ----------------------------
-- PCAP分析表结束
-- ----------------------------
