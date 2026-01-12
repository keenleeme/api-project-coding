
CREATE TABLE IF NOT EXISTS t_risk_behavior_ip_port_relation
(
    `risk_behavior_ip_port_relation_id` Int64,
    `risk_behavior_id` UInt64,
    `app_id` Int64,
    `app_ip` String,
    `app_port` Int32
)ENGINE ReplacingMergeTree
    ORDER BY (risk_behavior_ip_port_relation_id);