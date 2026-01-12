-- 创建可刷新物化视图刷新记录表
CREATE TABLE IF NOT EXISTS report_view_refreshes_log(
    `report_view_refreshes_log_id` String,
    `statistic_hour` Datetime64(6),
    `database` String,
    `view` String,
    `uuid` UUID,
    `status` String,
    `last_success_time` Nullable(DateTime),
    `last_success_duration_ms` Nullable(UInt64),
    `last_refresh_time` Nullable(DateTime),
    `last_refresh_replica` String,
    `next_refresh_time` Nullable(DateTime),
    `exception` String,
    `retry` UInt64,
    `progress` Float64,
    `read_rows` UInt64,
    `read_bytes` UInt64,
    `total_rows` UInt64,
    `written_rows` UInt64,
    `written_bytes` UInt64
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(statistic_hour)
ORDER BY (report_view_refreshes_log_id)
TTL toStartOfHour(statistic_hour) + INTERVAL 90 DAY;