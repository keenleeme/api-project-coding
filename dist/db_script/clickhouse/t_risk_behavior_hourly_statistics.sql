-- 创建行为风险小时统计表
CREATE TABLE IF NOT EXISTS t_risk_behavior_hourly_statistics(
    `risk_behavior_id` UInt64,
    `alarm_id` UInt64,
    `risk_behavior_hit_num` Int64,
    `last_active_time` DateTime64(6),
    `policy_behavior_level` Int16,
    `policy_behavior_name` String,
    `sip_region_name` String,
    `risk_behavior_data_tag_num` Int64,
    `risk_behavior_req_data_tag_name` Array(String),
    `risk_behavior_rsp_data_tag_name` Array(String),
    `statistic_hour` DateTime64,
    `create_time` DateTime64(6)
)ENGINE = ReplacingMergeTree
ORDER BY (risk_behavior_id, statistic_hour)
TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR;