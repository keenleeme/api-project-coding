
-- ----------------------------
-- 通知发送日志表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_notification_log"
(
    "notification_log_id"          int8                                NOT NULL,
    "notification_channel"         text COLLATE "pg_catalog"."default" NOT NULL,
    "notification_source"          text COLLATE "pg_catalog"."default",
    "notification_priority"        int4                                         DEFAULT 0,
    "notification_create_time"     timestamp(6)                        NOT NULL DEFAULT now(),
    "notification_send_time"       timestamp(6),
    "notification_send_cost"       int8,
    "message_receiver"             text COLLATE "pg_catalog"."default",
    "notification_send_status"     text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'queuing'::text,
    "notification_content"         jsonb                               NOT NULL,
    "notification_request_detail"  text COLLATE "pg_catalog"."default",
    "notification_send_result"     text COLLATE "pg_catalog"."default",
    "notification_response_detail" text COLLATE "pg_catalog"."default",
    "create_time"                  timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                  timestamp(6),
    "deleted"                      int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_notification_log_pkey" PRIMARY KEY ("notification_log_id")
    )
;

ALTER TABLE "public"."t_notification_log"
    OWNER TO "postgres";

CREATE INDEX IF NOT EXISTS "idx_message_receiver" ON "public"."t_notification_log" USING btree (
    "message_receiver"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_notification_channel" ON "public"."t_notification_log" USING btree (
    "notification_channel"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_notification_send_status" ON "public"."t_notification_log" USING btree (
    "notification_send_status"
    COLLATE "pg_catalog"."default"
    "pg_catalog"."text_ops"
    ASC NULLS LAST
    );

CREATE INDEX IF NOT EXISTS "idx_notification_send_time" ON "public"."t_notification_log" USING btree (
    "notification_send_time"
    "pg_catalog"."timestamp_ops"
    ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_notification_log"."notification_log_id" IS '通知日志主键ID';

COMMENT ON COLUMN "public"."t_notification_log"."notification_channel" IS '通知发送渠道（dingtalk钉钉，mail邮件，sms短信）';

COMMENT ON COLUMN "public"."t_notification_log"."notification_source" IS '通知消息来源';

COMMENT ON COLUMN "public"."t_notification_log"."notification_priority" IS '通知优先级，数字越大，越优先';

COMMENT ON COLUMN "public"."t_notification_log"."notification_create_time" IS '通知生成时间';

COMMENT ON COLUMN "public"."t_notification_log"."notification_send_time" IS '通知发送时间戳';

COMMENT ON COLUMN "public"."t_notification_log"."notification_send_cost" IS '通知发送耗时（毫秒）';

COMMENT ON COLUMN "public"."t_notification_log"."message_receiver" IS '通知接收人';

COMMENT ON COLUMN "public"."t_notification_log"."notification_send_status" IS '通知发送状态（success发送成功，failed发送失败，sending发送中，queuing排队中，cancel已取消）';

COMMENT ON COLUMN "public"."t_notification_log"."notification_content" IS '通知内容详情（每一种发送渠道的json格式不一样）';

COMMENT ON COLUMN "public"."t_notification_log"."notification_request_detail" IS '通知请求详情';

COMMENT ON COLUMN "public"."t_notification_log"."notification_send_result" IS '通知发送结果';

COMMENT ON COLUMN "public"."t_notification_log"."notification_response_detail" IS '通知响应详情';

COMMENT ON COLUMN "public"."t_notification_log"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_notification_log"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_notification_log"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_notification_log" IS '通知发送日志';

COMMENT ON INDEX "public"."idx_message_receiver" IS '通知接收人索引';

COMMENT ON INDEX "public"."idx_notification_channel" IS '通知发送渠道查询索引';

COMMENT ON INDEX "public"."idx_notification_send_status" IS '通知发送状态查询索引';

COMMENT ON INDEX "public"."idx_notification_send_time" IS '通知发送时间查询索引';
-- ----------------------------
-- 通知发送日志表结束
-- ----------------------------
