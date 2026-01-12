
-- ----------------------------
-- 配置同步项开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_config_sync_item"
(
    "sync_item_id"     serial8                             NOT NULL,
    "sync_item_type"   text COLLATE "pg_catalog"."default" NOT NULL,
    "sync_item_name"   text COLLATE "pg_catalog"."default" NOT NULL,
    "sync_item_config" text COLLATE "pg_catalog"."default",
    "sync_item_desc"   text COLLATE "pg_catalog"."default",
    "create_time"      timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"      timestamp(6),
    "deleted"          int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_config_sync_item_pkey" PRIMARY KEY ("sync_item_id"),
    CONSTRAINT "uk_sync_item_name" UNIQUE ("sync_item_name")
    )
;

ALTER TABLE "public"."t_config_sync_item"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_config_sync_item"."sync_item_id" IS '配置同步项主键ID';

COMMENT ON COLUMN "public"."t_config_sync_item"."sync_item_type" IS '配置同步项类型：table表，file文件，feature特性';

COMMENT ON COLUMN "public"."t_config_sync_item"."sync_item_name" IS '配置同步项的名称，根据sync_item_type的不同，这里可以为表名、文件名、功能名';

COMMENT ON COLUMN "public"."t_config_sync_item"."sync_item_config" IS '配置同步项的额外配置，可以为表的where条件，可以为功能配置';

COMMENT ON COLUMN "public"."t_config_sync_item"."sync_item_desc" IS '配置同步项的描述';

COMMENT ON COLUMN "public"."t_config_sync_item"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_config_sync_item"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_config_sync_item"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_sync_item_name" ON "public"."t_config_sync_item" IS '同步项名称唯一键';

COMMENT ON TABLE "public"."t_config_sync_item" IS '分布式配置同步项';
-- ----------------------------
-- 配置同步项结束
-- ----------------------------


-- ----------------------------
-- 配置同步项开始
-- ----------------------------
INSERT INTO "public"."t_config_sync_item" ("sync_item_type", "sync_item_name", "sync_item_config", "sync_item_desc",
                                           "create_time", "update_time", "deleted")
VALUES ('table', 't_config_sync_item', NULL, '分布式配置同步项', now(), NULL, 0),
       ('table', 't_data_tag', NULL, '数据标签', now(), NULL, 0),
       ('table', 't_data_tag_category', NULL, '数据标签分类', now(), NULL, 0),
       ('table', 't_data_tag_category_grade_relation', NULL, '数据标签分类分级关联表', now(), NULL, 0),
       ('table', 't_data_tag_classification_template', NULL, '数据标签分类分级模板', now(), NULL, 0),
       ('table', 't_data_tag_grade', NULL, '数据标签分级表', now(), NULL, 0),
       ('table', 't_dict_department', NULL, '部门组织字典', now(), NULL, 0),
       ('table', 't_dict_ip', NULL, 'IP字典', now(), NULL, 0),
       ('table', 't_dict_person', NULL, '人员信息字典', now(), NULL, 0),
       ('table', 't_log_delivery_inf', NULL, '日志外送接口', now(), NULL, 0),
       ('table', 't_log_delivery_task', NULL, '日志外送任务', now(), NULL, 0),
       ('table', 't_notification_group', NULL, '通知配置分组表', now(), NULL, 0),
       ('table', 't_person_department_relation', NULL, '人员与部门组织的关联关系', now(), NULL, 0),
       ('table', 't_policy_api_division', NULL, 'API划分策略表', now(), NULL, 0),
       ('table', 't_policy_behavior', NULL, '行为风险策略', now(), NULL, 0),
       ('table', 't_policy_behavior_api_api_relation', NULL, '行为策略指定API和API关联表', now(), NULL, 0),
       ('table', 't_policy_behavior_api_app_relation', NULL, '行为策略指定API和App关联表', now(), NULL, 0),
       ('table', 't_policy_fragility', NULL, '脆弱性策略配置', now(), NULL, 0),
       ('table', 't_policy_ids_rule', NULL, 'ids规则表', now(), NULL, 0),
       ('table', 't_policy_ip_nat', NULL, 'ip nat策略配置表', now(), NULL, 0),
       ('table', 't_policy_notification_group_relation', NULL, '策略与通知配置分组关联表', now(), NULL, 0),
       ('table', 't_policy_res_account_ignore_relation', NULL, '策略与ACCOUNT资源例外关联表', now(), NULL, 0),
       ('table', 't_policy_res_api_ignore_relation', NULL, '策略与API资源例外关联表', now(), NULL, 0),
       ('table', 't_policy_res_app_ignore_relation', NULL, '策略与APP资源例外关联表', now(), NULL, 0),
       ('table', 't_policy_ssl_cert', NULL, 'ssl证书策略配置表', now(), NULL, 0),
       ('table', 't_api_type_mark_rule', NULL, 'API类型打标规则表', now(), NULL, 0),
       ('table', 't_search_condition', NULL, '视图查询', now(), NULL, 0),
       ('table', 't_system_config',
        '{"where":"system_config_group in (''appDefinition'', ''ntp'', ''dingtalk'', ''mail'', ''sms'', ''dataCleanup'', ''dataRemoteBackup'', ''dataLocalBackup'', ''aidsc'', ''policyIpNat'', ''ailpha'', ''appLifeCycle'', ''accountLifeCycle'', ''apiLifeCycle'', ''hengnao'')","excludeFields":"system_config_id"}',
        '系统配置表', now(), NULL, 0),
       ('table', 'user_accessKey', NULL, '访问密码', now(), NULL, 0),
       ('table', 'user_config_changelog', NULL, '配置版本变更表', now(), NULL, 0),
       ('table', 'user_distributed_node', NULL, '分布式节点表', now(), NULL, 0),
       ('table', 'user_report_send_task', NULL, '报表订阅任务', now(), NULL, 0),
       ('table', 'user_roles', NULL, '角色表', now(), NULL, 0),
       ('table', 'user_tenant_config', NULL, '租户的相关配置', now(), NULL, 0),
       ('table', 'user_user', NULL, '用户表', now(), NULL, 0),
       ('table', 'user_user_config', NULL, '用户相关配置表', now(), NULL, 0),
       ('feature', 'license', NULL, '分布式许可', now(), NULL, 0),
       ('file', '/data/ssl', NULL, 'SSL流量解密私钥目录', now(), NULL, 0),
       ('table', 't_asset_group_user_authorization', NULL, '用户授权资产表', now(), NULL, 0),
       ('table', 't_asset_group', NULL, '资产分组表', now(), NULL, 0),
       ('table', 't_sensitive_shield', NULL, '敏感数据掩码表', now(), NULL, 0)
    ON CONFLICT DO NOTHING;
-- ----------------------------
-- 配置同步项结束
-- ----------------------------