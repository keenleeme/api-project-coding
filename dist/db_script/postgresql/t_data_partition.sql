-- ----------------------------
-- 数据分区记录表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_data_partition"
(
    "data_partition_id"       int8                                NOT NULL,
    "data_partition_date"     date                                NOT NULL,
    "online_data_status"      text COLLATE "pg_catalog"."default" NOT NULL,
    local_backup_data_status  text COLLATE "pg_catalog"."default" NOT NULL,
    remote_backup_data_status text COLLATE "pg_catalog"."default" NOT NULL,
    "online_data_size"        int8,
    "backup_data_size"        int8,
    "create_time"             timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"             timestamp(6),
    "deleted"                 int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_data_partition_pkey" PRIMARY KEY ("data_partition_id"),
    CONSTRAINT "uk_data_partition_date" UNIQUE ("data_partition_date")
    )
;

ALTER TABLE "public"."t_data_partition"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_local_backup_status" ON "public"."t_data_partition" USING btree (
    local_backup_data_status
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_online_data_status" ON "public"."t_data_partition" USING btree (
    "online_data_status"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_remote_backup_status" ON "public"."t_data_partition" USING btree (
    remote_backup_data_status
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_data_partition"."data_partition_id" IS '数据分区ID';

COMMENT ON COLUMN "public"."t_data_partition"."data_partition_date" IS '数据分区日期';

COMMENT ON COLUMN "public"."t_data_partition"."online_data_status" IS '在线数据的状态：online数据在线，cleared在线数据已清理，restored数据已恢复，restoring数据恢复中';

COMMENT ON COLUMN "public"."t_data_partition".local_backup_data_status IS '本地备份数据的状态：backedUp数据已备份，cleared备份数据已清理，backingUp数据备份中，noBackup未备份';

COMMENT ON COLUMN "public"."t_data_partition".remote_backup_data_status IS '远程备份数据的状态：uploaded已上传，noUpload未上传，uploading上传中';

COMMENT ON COLUMN "public"."t_data_partition"."online_data_size" IS '在线数据大小（b）';

COMMENT ON COLUMN "public"."t_data_partition"."backup_data_size" IS '备份数据大小（b）';

COMMENT ON COLUMN "public"."t_data_partition"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_data_partition"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_data_partition"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_data_partition_date" ON "public"."t_data_partition" IS '数据分区日期唯一键';

COMMENT ON TABLE "public"."t_data_partition" IS '数据分区';

COMMENT ON INDEX "public"."idx_local_backup_status" IS '本地备份数据状态查询索引';

COMMENT ON INDEX "public"."idx_online_data_status" IS '在线数据状态查询索引';

COMMENT ON INDEX "public"."idx_remote_backup_status" IS '远程备份数据状态查询索引';
-- ----------------------------
-- 数据分区记录表结束
-- ----------------------------
