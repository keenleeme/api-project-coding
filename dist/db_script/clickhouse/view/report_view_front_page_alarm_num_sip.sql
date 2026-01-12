-- 首页告警日志sip访问数量可刷新物化视图表
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_alarm_num_sip
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
-- 刷新重试次数 防止刷新异常
SETTINGS refresh_retries  = 3
APPEND
TO report_front_page_alarm_num_sip
AS (
    SELECT
        t1.sip,
        COUNT(1) AS visit_count,
        toStartOfHour(t1.create_time) AS create_time,
        toUnixTimestamp(toStartOfHour(t1.event_time_fmt)) AS event_time
    FROM log_alarm t1
    WHERE t1.sip IS NOT NULL AND t1.sip != ''
    -- 只统计过去1小时数据 同APPEND参数配合使用
    AND create_time >= toStartOfHour(now()) - INTERVAL 1 HOUR
    AND create_time < toStartOfHour(now())
    GROUP BY t1.sip,create_time,event_time
);