--访问趋势预统计可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_visit_num_trend
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO report_visit_num_trend
-- EMPTY
AS (
SELECT
    t1.api_id,
    t1.app_id,
    t1.is_api_audit,
    toStartOfInterval(t1.event_time_fmt, INTERVAL 1 HOUR ) AS trend_time,
    toStartOfInterval(t1.create_time, INTERVAL 1 HOUR ) AS create_time,
    count() AS trend_value
FROM log_audit t1
WHERE
    create_time >= toStartOfHour(now() - INTERVAL 1 HOUR)
    AND create_time < toStartOfHour(now())
GROUP BY trend_time,t1.api_id,t1.app_id,t1.is_api_audit,create_time
);