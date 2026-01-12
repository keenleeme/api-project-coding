CREATE TABLE IF NOT EXISTS t_risk_behavior_res_api_relation
(
    `risk_behavior_res_api_relation_id` Int64,
    `risk_behavior_id` UInt64,
    `api_id` UInt64,
    `create_time` DateTime64(6),
    `update_time` Nullable(DateTime64(6)),
    `deleted` Int16
)
ENGINE = ReplacingMergeTree
ORDER BY risk_behavior_res_api_relation_id
SETTINGS index_granularity = 8192;