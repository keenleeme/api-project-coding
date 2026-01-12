-- 首页告警日志sip访问数量预统计表
CREATE TABLE IF NOT EXISTS report_front_page_alarm_num_sip(
  `sip` String,
  `visit_count` UInt64,
  `event_time` UInt64,
  `create_time` Datetime64,
  `event_time_fmt` Datetime64 MATERIALIZED toDateTime64(toString(`event_time`),6),
    INDEX idx_sip sip TYPE set(0) GRANULARITY 4,
    INDEX idx_event_time_fmt event_time_fmt TYPE minmax GRANULARITY 4
    ) ENGINE ReplacingMergeTree
    PARTITION BY toYYYYMMDD(event_time_fmt)
    ORDER BY (sip,event_time,create_time)
-- 最大保留30天内统计数据
    TTL toStartOfDay(event_time_fmt) + INTERVAL 30 DAY;