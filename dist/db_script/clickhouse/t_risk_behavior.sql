-- 创建行为风险CK同步表
CREATE TABLE IF NOT EXISTS t_risk_behavior
(
    `risk_behavior_id` UInt64,
    `alarm_id` UInt64,
    `policy_behavior_id` Int64,
    `policy_behavior_name` String,
    `policy_behavior_level` Int16,
    `risk_behavior_body_info` String,
    `risk_behavior_body_class` String,
    `risk_behavior_hit_num` Int64,
    `risk_behavior_data_tag_num` Int64,
    `risk_behavior_req_data_tag_name` String,
    `risk_behavior_rsp_data_tag_name` String,
    `risk_behavior_sip_region_name` Nullable(String),
    `risk_behavior_curr_handle_status` String,
    `discover_time` DateTime64(6),
    `last_active_time` Nullable(DateTime64(6)),
    `ai_interpretation_analysis_conclusion` Nullable(Int16),
    INDEX idx_risk_behavior_id risk_behavior_id TYPE minmax GRANULARITY 8,
    INDEX idx_risk_behavior_curr_handle_status risk_behavior_curr_handle_status TYPE set(0) GRANULARITY 4
    ) ENGINE ReplacingMergeTree
    ORDER BY (risk_behavior_id);
