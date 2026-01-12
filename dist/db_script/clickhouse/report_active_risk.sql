CREATE TABLE IF NOT EXISTS report_active_risk
(
    app_id         Int64,
    risk_id        UInt64,
    alarm_level    Int16,
    policy_class   LowCardinality(String),
    risk_num       Int16,
    event_time     UInt64,
    event_time_fmt DateTime64(6) MATERIALIZED toDateTime64(toString(`event_time`),0),
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(event_time_fmt)
ORDER BY (event_time,app_id,risk_id,alarm_level,policy_class);