-- ----------------------------
-- 系统配置表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_system_config"
(
    "system_config_id"            serial8                             NOT NULL,
    "system_config_group"         text COLLATE "pg_catalog"."default" NOT NULL,
    "system_config_key"           text COLLATE "pg_catalog"."default" NOT NULL,
    "system_config_value"         text COLLATE "pg_catalog"."default",
    "system_config_default_value" text COLLATE "pg_catalog"."default",
    "system_config_desc"          text COLLATE "pg_catalog"."default",
    "create_time"                 timestamp(6)                        NOT NULL DEFAULT now(),
    "update_time"                 timestamp(6),
    "deleted"                     int2                                NOT NULL DEFAULT 0,
    CONSTRAINT "t_system_config_pkey" PRIMARY KEY ("system_config_id"),
    CONSTRAINT "uk_system_config_key" UNIQUE ("system_config_group", "system_config_key")
    )
;

ALTER TABLE "public"."t_system_config"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_system_config"."system_config_id" IS '系统配置主键ID';

COMMENT ON COLUMN "public"."t_system_config"."system_config_group" IS '系统配置组';

COMMENT ON COLUMN "public"."t_system_config"."system_config_key" IS '系统配置键';

COMMENT ON COLUMN "public"."t_system_config"."system_config_value" IS '系统配置值';

COMMENT ON COLUMN "public"."t_system_config"."system_config_default_value" IS '系统配置默认值';

COMMENT ON COLUMN "public"."t_system_config"."system_config_desc" IS '系统配置描述';

COMMENT ON COLUMN "public"."t_system_config"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_system_config"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_system_config"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_system_config_key" ON "public"."t_system_config" IS '系统配置的组和键唯一索引';

COMMENT ON TABLE "public"."t_system_config" IS '系统配置';
-- ----------------------------
-- 系统配置表结束
-- ----------------------------

        -- ----------------------------
-- 系统配置表内置配置开始
-- ----------------------------
INSERT INTO "t_system_config"("system_config_group", "system_config_key",
                              "system_config_value", "system_config_default_value", "system_config_desc",
                              "create_time", "update_time", "deleted")
VALUES ('ntp', 'server', NULL, NULL, '时间同步服务器', now(), NULL, 0),
       ('ntp', 'autoSync', 'false', 'false', '时间同步是否自动同步', now(), NULL, 0),
       ('systemAlarm', 'saveDays', '180', '180', '系统告警保存天数', now(), NULL, 0),
       ('systemAlarm', 'systemAlarmConfig','{"cpu":{"enable":true,"threshold":100,"alarmLevel":3},"memory":{"enable":true,"threshold":100,"alarmLevel":3},"disk":{"enable":true,"threshold":100,"alarmLevel":3},"notifyPeriodValue":3600,"notifyPeriodUnit":"s"}','{"cpu":{"enable":true,"threshold":100,"alarmLevel":3},"memory":{"enable":true,"threshold":100,"alarmLevel":3},"disk":{"enable":true,"threshold":100,"alarmLevel":3},"notifyPeriodValue":3600,"notifyPeriodUnit":"s"}','系统告警配置', NOW(), NOW(), 0),
       ('systemAlarm', 'systemAlarmCursor',NULL,NULL,'系统告警统计游标', NOW(), NOW(), 0),
       ('dingtalk', 'dingtalkEnable', '0', '0', '钉钉配置是否启用', now(), NULL, 0),
       ('dingtalk', 'dingtalkChannel', NULL, NULL, '钉钉通知渠道', now(), NULL, 0),
       ('dingtalk', 'dingtalkWebhookURL', NULL, NULL, '钉钉机器人webhook地址', now(), NULL, 0),
       ('dingtalk', 'dingtalkWebhookSecret', NULL, NULL, '钉钉机器人密钥', now(), NULL, 0),
       ('dingtalk', 'dingtalkAppKey', NULL, NULL, '钉钉工作通知的应用key', now(), NULL, 0),
       ('dingtalk', 'dingtalkAppSecret', NULL, NULL, '钉钉工作通知的应用密钥', now(), NULL, 0),
       ('dingtalk', 'dingtalkAppAgent', NULL, NULL, '钉钉工作通知的应用ID', now(), NULL, 0),
       ('mail', 'mailEnable', '0', '0', '邮箱配置是否启用', now(), NULL, 0),
       ('mail', 'mailServerHost', NULL, NULL, '邮箱服务器地址', now(), NULL, 0),
       ('mail', 'mailServerPort', NULL, NULL, '邮箱服务器端口', now(), NULL, 0),
       ('mail', 'mailFrom', NULL, NULL, '发件人邮箱', now(), NULL, 0),
       ('mail', 'mailSmtpAuth', '1', '1', '开启SMTP认证', now(), NULL, 0),
       ('mail', 'mailAuthUsername', NULL, NULL, '邮箱用户名', now(), NULL, 0),
       ('mail', 'mailAuthPassword', NULL, NULL, '邮箱密码', now(), NULL, 0),
       ('mail', 'mailSSLEnable', NULL, NULL, '邮箱是否开启SSL加密', now(), NULL, 0),
       ('mail', 'messageEncode', 'UTF8', 'UTF8', '邮箱消息编码', now(), NULL, 0),
       ('mail', 'mailStarttlsEnable', '0', '0', '邮箱是否开启Starttls加密', now(), NULL, 0),
       ('sms', 'smsEnable', '0', '0', '短信通知是否启用', now(), NULL, 0),
       ('sms', 'smsChannel', NULL, NULL, '短信发送渠道', now(), NULL, 0),
       ('sms', 'httpSmsURL', NULL, NULL, 'HTTP短信调用URL', now(), NULL, 0),
       ('sms', 'httpSmsMethod', NULL, NULL, 'HTTP短信请求方法', now(), NULL, 0),
       ('sms', 'httpSmsHeaders', '[]', '[]', 'HTTP短信请求头', now(), NULL, 0),
       ('sms', 'httpSmsBody', NULL, NULL, 'HTTP短信请求体', now(), NULL, 0),
       ('sms', 'dbSmsDbType', NULL, NULL, '数据库短信数据库类型', now(), NULL, 0),
       ('sms', 'dbSmsHost', NULL, NULL, '数据库短信数据库IP', now(), NULL, 0),
       ('sms', 'dbSmsPort', NULL, NULL, '数据库短信数据库端口', now(), NULL, 0),
       ('sms', 'dbSmsDbName', NULL, NULL, '数据库短信数据库名称/SID', now(), NULL, 0),
       ('sms', 'dbSmsUsername', NULL, NULL, '数据库短信用户名', now(), NULL, 0),
       ('sms', 'dbSmsPassword', NULL, NULL, '数据库短信密码', now(), NULL, 0),
       ('sms', 'dbSmsSql', NULL, NULL, '数据库短信SQL语句', now(), NULL, 0),
       ('sms', 'messageEncode', 'UTF8', 'UTF8', '数据库短信消息编码', now(), NULL, 0),
       ('notificationCleanup', 'queuingMaxCount', '10000', '10000', '排队中的通知日志最多保留条数（0代表不限制）', now(), NULL, 0),
       ('notificationCleanup', 'processedMaxCount', '10000', '10000', '处理过的日志最多保留条数（0代表不限制）', now(), NULL, 0),
       ('dataCleanup', 'enable', '1', '1', '数据清理是否启用', now(), NULL, 0),
       ('dataCleanup', 'onlineMaxPercent', '85', '85', '在线数据最大占用空间百分比', now(), NULL, 0),
       ('dataCleanup', 'onlineMaxDays', '180', '180', '在线数据最大保存天数', now(), NULL, 0),
       ('dataCleanup', 'backupMaxPercent', '10', '10', '备份数据最大占用空间百分比', now(), NULL, 0),
       ('dataCleanup', 'allMaxPercent', '95', '95', '所有数据最大占用空间百分比', now(), NULL, 0),
       ('dataCleanup', 'onlineSSDMaxPercent', '70', '70', '固态硬盘中的在线数据最大占用固态硬盘的百分比', now(), NULL, 0),
       ('dataRemoteBackup', 'enable', '0', '0', '数据远程备份是否启用', now(), NULL, 0),
       ('dataRemoteBackup', 'protocol', NULL, NULL, '数据远程备份连接协议', now(), NULL, 0),
       ('dataRemoteBackup', 'host', NULL, NULL, '数据远程备份连接地址', now(), NULL, 0),
       ('dataRemoteBackup', 'port', NULL, NULL, '数据远程备份连接端口', now(), NULL, 0),
       ('dataRemoteBackup', 'username', NULL, NULL, '数据远程备份连接账号', now(), NULL, 0),
       ('dataRemoteBackup', 'password', NULL, NULL, '数据远程备份连接密码', now(), NULL, 0),
       ('dataRemoteBackup', 'remotePath', NULL, NULL, '数据远程备份到的路径', now(), NULL, 0),
       ('dataRemoteBackup', 'extraConfig', NULL, NULL, '数据远程备份其他参数', now(), NULL, 0),
       ('dataLocalBackup', 'enable', '1', '1', '数据本地备份是否启用', now(), NULL, 0),
       ('dataLocalBackup', 'beforeDays', '2', '2', '数据本地备份几天之前的数据', now(), NULL, 0),
       ('dataLocalBackup', 'executeTime', '04:00', '04:00', '数据本地备份执行时间', now(), NULL, 0),
       ('dataLocalBackup', 'compressLevel', '1', '1', '数据本地备份压缩等级', now(), NULL, 0),
       ('accountPick', 'accountPickAutoConfig', '1', '1', '账号提取是否自动配置', now(), NULL, 0),
       ('accountPick', 'accountPickApiType', 'all', 'all', '账号自动提取API类型', now(), NULL, 0),
       ('accountPick', 'accountPickKeyword', '[]', '[]', '账号自动提取关键词', now(), NULL, 0),
       ('accountPick', 'accountPickTokenKeyword', '[]', '[]', '账号自动提取凭证关键词', now(), NULL, 0),
       ('accountPickInner', 'httpLoginConfig', NULL, NULL, '账号提取内部使用配置', now(), NULL, 0),
       ('aidsc', 'aidscEnable', '0', '0', '对接数据安全管控平台是否启用', now(), NULL, 0),
       ('aidsc', 'aidscEndpoint', NULL, NULL, '数据安全管控平台地址', now(), NULL, 0),
       ('aidsc', 'aidscExtraConfig', NULL, NULL, '数据安全管控平台其他配置', now(), NULL, 0),
       ('aidsc', 'aidscKafkaAddress', NULL, NULL, '数据安全管控平台Kafka配置(数据预统计)', now(), NULL, 0),
       ('aidsc', 'aidscFieldLengthLimitConfig', '{"alarmDelivery":{"reqUrl": 1000,"reqBody": 1000,"rspBody": 1000}}', '{"alarmDelivery":{"reqUrl": 1000,"reqBody": 1000,"rspBody": 1000}}', 'Aidsc平台发送数据字段长度限制配置', now(), now(), 0),
       ('appLifeCycle', 'appLifeCycleMarkPeriod', '30', '30', '应用生命周期自动打标周期配置', now(), NULL, 0),
       ('accountLifeCycle', 'accountLifeCycleMarkPeriod', '30', '30', '账号生命周期自动打标周期配置', now(), NULL, 0),
       ('apiLifeCycle', 'apiLifeCycleMarkPeriod', '30', '30', 'API生命周期自动打标周期配置', now(), NULL, 0),
       ('trafficReceiving', 'flowMirroringEnable', '1', '1', '镜像流量接收是否启用', now(), NULL, 0),
       ('trafficReceiving', 'agentReceivingEnable', '1', '1', 'agent流量接收是否启用', now(), NULL, 0),
       ('trafficReceiving', 'logDockingEnable', '0', '0', '日志审计对接是否启用', now(), NULL, 0),
       ('aigent', 'zipWord', 'ePb%R7XW#$', 'ePb%R7XW#$', 'AiGent升级包解压码', now(), NULL, 0),
       ('policyIpNat', 'policyIpNatEnable', 'enable', 'enable', 'ip nat策略配置使能标识：enable-开启 disable-禁止', now(), NULL, 0),
       ('riskBehavior', 'riskBehaviorIdsSpiltSize', '5000', '5000', '行为风险详情-风险性分析id集合分割数量', now(), NULL, 0),
       ('riskBehavior', 'riskBehaviorIpPortRelationInitEnable', 'disable', 'disable', '行为风险ip和port关系表初始化是否启用', now(), NULL, 0),
       ('riskBehavior', 'riskBehaviorResApiRelationInitEnable', 'enable', 'enable', '行为风险ID和API资源ID关系表初始化是否启用', now(), NULL, 0),
       ('riskBehavior', 'riskBehaviorUserPortraitAnalysisPeriod', '1', '1', '行为风险用户画像分析周期', now(), NULL, 0),
       ('dataEye', 'switchDataEyeVersionConfig', '0', '0', '切换DataEye版本配置', now(), NULL, 0),
       ('apiAutoMerge', 'apiAutoMergeThreshold', '10', '10', 'API自动合并阈值', now(), NULL, 0),
       ('apiAutoMerge', 'apiAutoMergeEnable', '1', '1', 'API自动合并是否启用',  now(), NULL, 0),
       ('appAutoMerge', 'appAutoMergeEnable', '0', '0', 'APP自动合并是否启用',  now(), NULL, 0),
       ('idsRule', 'idsRuleFileMD5', '', '', 'ids规则文件，文件MD5', now(), NULL, 0),
       ('ailpha', 'ailphaEnable', '0', '0', '对接AiLPHA态势平台是否启用', now(), NULL, 0),
       ('ailpha', 'ailphaAlarmKafkaTopic', NULL, NULL, '对接AiLPHA态势平台告警日志TOPIC', now(), NULL, 0),
       ('ailpha', 'ailphaAlarmKafkaAddress', NULL, NULL, '对接AiLPHA态势平台告警日志Kafka配置', now(), NULL, 0),
       ('ailpha', 'ailphaAlarmKafkaCompressionType', NULL, NULL, '对接AiLPHA态势平台告警日志Kafka压缩方式', now(), NULL, 0),
       ('ailpha', 'ailphaAuditKafkaTopic', NULL, NULL, '对接AiLPHA态势平台审计日志TOPIC', now(), NULL, 0),
       ('ailpha', 'ailphaAuditKafkaAddress', NULL, NULL, '对接AiLPHA态势平台审计日志Kafka配置', now(), NULL, 0),
       ('ailpha', 'ailphaAuditKafkaCompressionType', NULL, NULL, '对接AiLPHA态势平台审计日志Kafka压缩方式', now(), NULL, 0),
       ('logAuditAgg', 'logAuditAggInitEnable', '0', '0', '审计日志聚合数据初始化是否启用', now(), NULL, 0),
       ('logAuditAgg', 'logAuditAggEnable', '0', '0', '审计日志聚合数据功能是否启用', now(), NULL, 0),
       ('logAuditAgg', 'logAuditAggInitStartTime', NULL, NULL, '审计日志聚合数据初始化开始时间', now(), NULL, 0),
       ('logAuditAgg', 'logAuditAggInitEndTime', NULL, NULL, '审计日志聚合数据初始化结束时间', now(), NULL, 0),
       ('appNameFind', 'config', NULL, '{"autofindenable":0,"rule_list":{"contain_keys":"系统\r\n平台","not_contain_keys":"-\r\n—\r\n——\r\n，\r\n欢迎\r\n首页\r\ntomcat\r\napache\r\n错误\r\n,\r\nerror\r\n登陆\r\n登录"}}', '应用名称自动提取配置信息', now(), NULL, 0),
       ('sensitiveShield', 'initDataFlag', '0', '1', '敏感数据脱敏掩码初始化标识：0-需要初始化 1-不需要初始化', now(), NULL, 0),
       ('resStatistics', 'apiStatisticsCursor', NULL, NULL, 'API资源统计游标', now(), NULL, 0),
       ('resStatistics', 'urlStatisticsCursor', NULL, NULL, 'URL资源统计游标', now(), NULL, 0),
       ('resStatistics', 'appStatisticsCursor', NULL, NULL, 'APP资源统计游标', now(), NULL, 0),
       ('appDefinition', 'appDefinitionMode', 'ipPort', 'ipPort', '应用定义规则', now(), NULL, 0),
       ('appDefinition', 'appDefinitionSteps', '1', '1', '应用定义修改次数', now(), NULL, 0),
       ('hengnao', 'hengnaoEnable', 'disable', 'disable', '对接恒脑是否启用', now(), NULL, 0),
       ('hengnao', 'installTime', FLOOR(EXTRACT(EPOCH FROM NOW()) * 1000), FLOOR(EXTRACT(EPOCH FROM NOW()) * 1000), '对接恒脑设备上线时间', now(), NULL, 0),
       ('hengnao', 'batchSize', '250', '250', '对接恒脑聚合API批量调用大小', now(), NULL, 0),
       ('hengnao', 'appKey', NULL, NULL, '对接恒脑应用标识', now(), NULL, 0),
       ('hengnao', 'appSecret', NULL, NULL, '对接恒脑应用密钥', now(), NULL, 0),
       ('hengnao', 'serverUrl', NULL, NULL, '对接恒脑服务地址', now(), NULL, 0),
       ('hengnao', 'apiJudgeId', '5dafb0ae-6085-499b-a7d1-3f609f6cfca7', '5dafb0ae-6085-499b-a7d1-3f609f6cfca7', '对接恒脑API研判ID', now(), NULL, 0),
       ('hengnao', 'apiAggregateId', 'b78e7d49-3bc9-490a-b969-cdb3134796f8', 'b78e7d49-3bc9-490a-b969-cdb3134796f8', '对接恒脑API聚合ID', now(), NULL, 0),
       ('hengnao', 'apiMarkId', 'f9cc3d84-a1f2-46fa-8f93-b64c9f51d2f0', 'f9cc3d84-a1f2-46fa-8f93-b64c9f51d2f0', '对接恒脑API打标ID', now(), NULL, 0),
       ('hengnao', 'aiAutoCorrectEnable', 'disable', 'disable', 'AI自动纠偏是否启用', now(), NULL, 0),
       ('hengnao', 'lastExecuteTime', NULL, NULL, '对接恒脑上次执行时间', now(), NULL, 0),
       ('hengnao', 'anHengRobotEnable', 'disable', 'disable', '小安小恒机器人是否启用', now(), NULL, 0),
       ('hengnao', 'maxConnectCount', '10', '10', '对接恒脑最大连接数', now(), NULL, 0),
       ('hengnao', 'maxPacketLength', '5000', '5000', '对接恒脑最大报文长度', now(), NULL, 0),
       ('hengnao', 'intelligenceJudgePolicyName', '明文密码传输,脱敏策略不彻底,单次数据量过大,GET方式执行高危操作,单次返回类型过多,数据库查询接口,登录弱密码,明文密码透出,登录错误提示不合理,鉴权信息在URL中,在cookie中保存密码,未禁用目录浏览,敏感信息在URL中,CSRF跨站请求伪造,敏感接口参数可遍历,敏感接口未鉴权,认证令牌有效期过长,脱敏策略不一致,数据库操作接口,数据库配置信息泄漏,敏感文件泄露,敏感接口访问,源代码泄漏,系统信息泄漏,未授权访问漏洞,服务错误信息泄露,水平越权', '明文密码传输,脱敏策略不彻底,单次数据量过大,GET方式执行高危操作,单次返回类型过多,数据库查询接口,登录弱密码,明文密码透出,登录错误提示不合理,鉴权信息在URL中,在cookie中保存密码,未禁用目录浏览,敏感信息在URL中,CSRF跨站请求伪造,敏感接口参数可遍历,敏感接口未鉴权,认证令牌有效期过长,脱敏策略不一致,数据库操作接口,数据库配置信息泄漏,敏感文件泄露,敏感接口访问,源代码泄漏,系统信息泄漏,未授权访问漏洞,服务错误信息泄露,水平越权', '对接恒脑智能体研判的风险策略名称', now(), NULL, 0),
       ('hengnao', 'riskFragilityJudgeId', 'ab4ba5f7-d0cf-41ae-92d0-07897680f299', 'ab4ba5f7-d0cf-41ae-92d0-07897680f299', '对接恒脑风险研判ID', now(), NULL, 0),
       ('hengnao', 'attackRiskJudgeEnable', 'enable', 'enable', '对接恒脑攻击性风险研判开关', now(), NULL, 0),
       ('hengnao', 'aiAutoInterpretationApiEnable', 'enable', 'enable', '对接恒脑AI自动解读API是否启用', now(), NULL, 0),
       ('hengnao', 'apiMarkMaxPacketLength', '12000', '12000', '对接恒脑API打标最大报文长度', now(), NULL, 0),
       ('hengnao', 'riskBehaviorJudgeId', '5f94cbb7-1bbf-4823-b9a1-521859799ae5', '5f94cbb7-1bbf-4823-b9a1-521859799ae5', '对接恒脑行为风险研判ID', now(), NULL, 0),
       ('hengnao', 'accountBruteForcePacketCount', '20', '20', '行为风险的账号暴力破解每批次报文条数', now(), NULL, 0)

    ON CONFLICT DO NOTHING;
-- ----------------------------
-- 系统配置表内置配置结束
-- ----------------------------
