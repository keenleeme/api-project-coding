-- API暴露数据标签分布(数据标签值去重量)预统计表
CREATE TABLE IF NOT EXISTS report_data_tag_values(
    `api_id` UInt64,
    `app_id` Int64,
    `is_api_audit` UInt8,
    `data_tag_key` LowCardinality(String),
    `data_tag_key_count` UInt8,
    `data_tag_values` Array(String),
    `login_user` LowCardinality(String),
    `event_time` UInt64,
    `create_time` Datetime64,
    `event_time_fmt` Datetime64 MATERIALIZED toDateTime64(toString(`event_time`),6),
    `data_tag_values_length` UInt8 MATERIALIZED length(data_tag_values),
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8,
    INDEX idx_app_id app_id TYPE minmax GRANULARITY 8,
    INDEX idx_login_user login_user TYPE set(0) GRANULARITY 4,
    INDEX idx_is_api_audit is_api_audit TYPE set(0) GRANULARITY 4,
    INDEX idx_data_tag_key data_tag_key TYPE set(0) GRANULARITY 4,
    INDEX idx_event_time_fmt event_time_fmt TYPE minmax GRANULARITY 4,
    INDEX idx_create_time create_time TYPE minmax GRANULARITY 4
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(event_time_fmt)
ORDER BY (event_time,create_time,api_id,app_id,is_api_audit,data_tag_key,login_user);
