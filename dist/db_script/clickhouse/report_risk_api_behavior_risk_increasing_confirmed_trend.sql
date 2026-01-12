CREATE TABLE IF NOT EXISTS report_risk_api_behavior_risk_increasing_confirmed_trend
(
    trend_value    UInt16,
    app_id         Int64,
    trend_time     UInt64,
    trend_time_fmt DateTime64(6) MATERIALIZED toDateTime64(toString(`trend_time`),0)
) ENGINE ReplacingMergeTree
PARTITION BY toYYYYMM(trend_time_fmt)
ORDER BY (trend_time,app_id);