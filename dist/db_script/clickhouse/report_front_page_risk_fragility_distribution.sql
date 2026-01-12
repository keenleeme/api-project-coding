-- 首页 脆弱性风险分布预统计表
CREATE TABLE IF NOT EXISTS report_front_page_risk_fragility_distribution(
    `policy_id` UInt64,
    `alarm_name` String,
    `alarm_num` UInt64
) ENGINE ReplacingMergeTree
    ORDER BY (policy_id,alarm_name);