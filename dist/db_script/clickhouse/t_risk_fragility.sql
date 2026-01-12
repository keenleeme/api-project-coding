CREATE TABLE IF NOT EXISTS t_risk_fragility(
    `risk_fragility_id` UInt64,
    `app_id` Int64,
    `api_id` UInt64,
    `policy_fragility_id` Int64,
    `policy_fragility_name` String,
    `policy_fragility_level` Int16,
    `discover_time` DateTime64(6),
    `last_active_time` Nullable(DateTime64(6)),
    `risk_fragility_curr_handle_status` String,
    `api_class` LowCardinality(String),
    `ai_interpretation_is_malicious` Int16,
    `ai_interpretation_is_success` Int16,
    `risk_fragility_rsp_success` Int16,
    INDEX idx_risk_fragility_id risk_fragility_id TYPE minmax GRANULARITY 8,
    INDEX idx_app_id app_id TYPE minmax GRANULARITY 8,
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8,
    INDEX idx_risk_fragility_curr_handle_status risk_fragility_curr_handle_status TYPE set(0) GRANULARITY 4
) ENGINE ReplacingMergeTree
ORDER BY (risk_fragility_id);
