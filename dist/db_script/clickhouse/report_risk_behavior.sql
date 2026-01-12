CREATE TABLE IF NOT EXISTS report_risk_behavior
(
    app_id                   Int64,
    policy_behavior_name     String,
    policy_behavior_level    Int16,
    risk_behavior_body_info  String,
    risk_behavior_body_class String,
    discover_time            UInt64,
    discover_time_fmt        DateTime64(6) MATERIALIZED toDateTime64(toString(`discover_time`),0),
    last_active_time         UInt64,
    last_active_time_fmt     DateTime64(6) MATERIALIZED toDateTime64(toString(`last_active_time`),0),
    risk_policy_num          Int16
) ENGINE ReplacingMergeTree
ORDER BY (discover_time,last_active_time,app_id,policy_behavior_name,policy_behavior_level,risk_behavior_body_info,risk_behavior_body_class);