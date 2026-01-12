-- 首页访问流向处理可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_access_flow_direction
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
APPEND
TO report_front_page_access_flow_direction
-- EMPTY
AS (
    SELECT
        IF(empty(t1.login_user),'--',t1.login_user) AS account,
        t1.sip,
        t1.app_id AS app_id,
        COUNT(1) AS visit_count,
        toStartOfHour(t1.create_time) AS create_time,
        toUnixTimestamp(toStartOfHour(t1.event_time_fmt)) AS event_time
    FROM log_audit t1
    WHERE t1.sip IS NOT NULL AND t1.sip != ''
    AND create_time >= toStartOfHour(now()) - INTERVAL 1 HOUR
    AND create_time < toStartOfHour(now())
    GROUP BY account,t1.sip,app_id,create_time,event_time
);