
-- ----------------------------
-- 通知配置分组表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_notification_group" (
                                                               "notification_group_id" int8 NOT NULL,
                                                               "notification_group_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                               "notification_group_comment" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::text,
                                                               "notification_group_channel" text COLLATE "pg_catalog"."default" NOT NULL,
                                                               "notification_group_config" jsonb NOT NULL DEFAULT '{}'::jsonb,
                                                               "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_notification_group_pk" PRIMARY KEY ("notification_group_id")
    )
;

ALTER TABLE "public"."t_notification_group"
    OWNER TO "postgres";

CREATE UNIQUE INDEX IF NOT EXISTS "t_notification_group_name_channel_uindex" ON "public"."t_notification_group" USING btree (
    "notification_group_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
    "notification_group_channel" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_notification_group"."notification_group_id" IS '通知配置分组主键ID';

COMMENT ON COLUMN "public"."t_notification_group"."notification_group_name" IS '通知配置分组名称';

COMMENT ON COLUMN "public"."t_notification_group"."notification_group_comment" IS '通知配置分组备注说明';

COMMENT ON COLUMN "public"."t_notification_group"."notification_group_channel" IS '知配置发送渠道：dingtalk钉钉，mail邮件，sms短信';

COMMENT ON COLUMN "public"."t_notification_group"."notification_group_config" IS '通知配置';

COMMENT ON COLUMN "public"."t_notification_group"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_notification_group"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_notification_group"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_notification_group" IS '通知配置分组表';
-- ----------------------------
-- 通知配置分组表结束
-- ----------------------------
