-- 首页 行为风险新增趋势可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_risk_behavior_new_trend
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_behavior
SETTINGS refresh_retries  = 3
TO report_front_page_risk_behavior_new_trend
AS (
 SELECT
    formatDateTime(t2.trend_time,'%Y-%m-%d') AS trend_time,
    t2.trend_value
    FROM (
    SELECT
    toStartOfInterval(t1.discover_time, INTERVAL 1 DAY) AS trend_time,
    count() AS trend_value
    FROM t_risk_behavior t1
    WHERE t1.discover_time > now() - INTERVAL 1 MONTH
    AND t1.discover_time < now()
    AND t1.risk_behavior_curr_handle_status != 'excluded'
    GROUP BY trend_time
    ORDER BY trend_time WITH FILL
    FROM toStartOfDay(now()-INTERVAL 1 MONTH)
    TO toStartOfDay(now())
    STEP (INTERVAL 1 DAY)
    )t2
);