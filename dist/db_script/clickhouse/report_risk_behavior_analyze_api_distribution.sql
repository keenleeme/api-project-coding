CREATE TABLE IF NOT EXISTS report_risk_behavior_analyze_api_distribution(
`risk_behavior_id` UInt64,
`api_id` UInt64,
`dip` String,
`dport` UInt16,
`risk_behavior_api_visit_num` UInt64,
`event_time` UInt64,
`create_time` DateTime64(3),
`event_time_fmt` DATETIME64 MATERIALIZED toDateTime64(toString(`event_time`),6),
INDEX idx_api_id api_id TYPE minmax GRANULARITY 8
    )ENGINE ReplacingMergeTree
PARTITION BY toYYYYMMDD(event_time_fmt)
ORDER BY(risk_behavior_id,api_id,dip,dport,event_time,create_time);