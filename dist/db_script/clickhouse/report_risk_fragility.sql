CREATE TABLE IF NOT EXISTS report_risk_fragility
(
    app_id                   Int64,
    api_id                   UInt64,
    policy_fragility_level   Int16,
    policy_fragility_name    String,
    discover_time            UInt64,
    discover_time_fmt        DateTime64(6) MATERIALIZED toDateTime64(toString(`discover_time`),0),
    last_active_time         UInt64,
    last_active_time_fmt     DateTime64(6) MATERIALIZED toDateTime64(toString(`last_active_time`),0),
    risk_policy_num          Int16,
    risk_policy_repaired_num Int16
) ENGINE ReplacingMergeTree
ORDER BY (discover_time,last_active_time,policy_fragility_level,policy_fragility_name,app_id,api_id);