CREATE TABLE IF NOT EXISTS t_policy_behavior
(
    `policy_behavior_id` Int64,
    `policy_behavior_name` String,
    `policy_behavior_status` String,
    `policy_behavior_source` String,
    `policy_behavior_desc` String,
    `policy_behavior_level` Int16,
    `policy_behavior_body` String,
    `policy_behavior_api` String,
    `policy_behavior_notification` String,
    `policy_behavior_check_rule` String,
    `policy_behavior_ignore_rule` String,
    `policy_behavior_protocol` String,
    `policy_behavior_log_type` String,
    `policy_behavior_type` String,
    `policy_behavior_risk_type` Nullable(String),
    `create_time` DateTime64(6),
    `update_time` Nullable(DateTime64(6)),
    `deleted` Int16
)
ENGINE = ReplacingMergeTree
ORDER BY policy_behavior_id
SETTINGS index_granularity = 8192;