-- 行为风险性分析预统计表
CREATE TABLE IF NOT EXISTS report_risk_behavior_analyze(
    `risk_behavior_id` UInt64,
    `sip` String,
    `risk_behavior_num` UInt64,
    `file_download_num` UInt64,
    `file_upload_num` UInt64,
    `data_tag_num` UInt64,
    `sip_region_name` String,
    `login_user` String,
    `user_agent` String,
    `app_id` Int64,
    `api_id` UInt64,
    `is_api_audit` Int64,
    `create_time` Datetime64(3),
    `event_time` UInt64,
    `is_ipv4` UInt8 MATERIALIZED isIPv4String(sip),
    `sip_decimal` UInt128 MATERIALIZED reinterpretAsInt128(reverse(IPv6StringToNumOrDefault(sip))),
    `event_time_fmt` Datetime64 MATERIALIZED toDateTime64(toString(`event_time`),6),
    INDEX idx_is_api_audit is_api_audit TYPE set(0) GRANULARITY 4,
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8,
    INDEX idx_app_id app_id TYPE minmax GRANULARITY 8,
    INDEX idx_is_ipv4 is_ipv4 TYPE set(0) GRANULARITY 4,
    INDEX idx_sip_decimal sip_decimal TYPE minmax GRANULARITY 8,
    INDEX idx_event_time_fmt event_time_fmt TYPE minmax GRANULARITY 4
    )ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(event_time_fmt)
ORDER BY (risk_behavior_id,sip,sip_region_name,login_user,user_agent,app_id,api_id,is_api_audit);