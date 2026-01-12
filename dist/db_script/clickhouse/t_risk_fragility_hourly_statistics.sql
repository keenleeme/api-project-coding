-- 创建行为风险小时统计表
CREATE TABLE IF NOT EXISTS t_risk_fragility_hourly_statistics(
    `risk_fragility_id` UInt64,
    `alarm_id` UInt64,
    `last_active_time` DateTime64(6),
    `policy_fragility_level` Int16,
    `policy_fragility_name` String,
    `risk_fragility_rsp_success` Int16,
    `statistic_hour` DateTime64,
    `create_time` DateTime64(6)
)ENGINE = ReplacingMergeTree
PARTITION BY toYYYYMMDD(statistic_hour)
ORDER BY (risk_fragility_id, statistic_hour)
TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR;