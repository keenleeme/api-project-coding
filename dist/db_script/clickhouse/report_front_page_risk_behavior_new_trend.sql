-- 首页 行为风险新增趋势预统计表
CREATE TABLE IF NOT EXISTS report_front_page_risk_behavior_new_trend(
    `trend_time` DateTime64,
    `trend_value` UInt64
) ENGINE ReplacingMergeTree
    PARTITION BY toYYYYMMDD(trend_time)
    ORDER BY (trend_time)
-- 最大保留30天内统计数据
    TTL toStartOfDay(trend_time) + INTERVAL 30 DAY;