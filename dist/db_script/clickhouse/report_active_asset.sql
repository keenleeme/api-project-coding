CREATE TABLE IF NOT EXISTS report_active_asset
(
    app_id         Int64,
    api_id         UInt64,
    is_api_audit   UInt16,
    login_user     String,
    event_time     UInt64,
    event_time_fmt DateTime64(6) MATERIALIZED toDateTime64(toString(`event_time`),0),
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(event_time_fmt)
ORDER BY (event_time,app_id,api_id,is_api_audit,login_user);