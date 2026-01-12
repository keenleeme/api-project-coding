-- 访问趋势预统计表
CREATE TABLE IF NOT EXISTS report_visit_num_trend(
    `api_id` UInt64,
    `app_id` Int64,
    `is_api_audit` UInt16,
    `trend_time` UInt64,
    `trend_value` UInt8,
    `create_time` Datetime64(3),
    `trend_time_fmt` Datetime64 MATERIALIZED toDateTime64(toString(`trend_time`),6),
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8,
    INDEX idx_trend_time_fmt trend_time_fmt TYPE minmax GRANULARITY 4,
    INDEX idx_create_time create_time TYPE minmax GRANULARITY 4
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(trend_time_fmt)
ORDER BY (trend_time,create_time,api_id,app_id,is_api_audit);