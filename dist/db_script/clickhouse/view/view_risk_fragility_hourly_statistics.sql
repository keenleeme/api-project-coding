-- 创建行为风险小时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_risk_fragility_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_risk_fragility_hourly_statistics
AS(
SELECT
    t1.risk_id AS risk_fragility_id,
    MAX(t1.alarm_id) AS alarm_id,
    MAX(t1.event_time_fmt) AS last_active_time,
    argMax(t1.alarm_level,t1.alarm_id) AS policy_fragility_level,
    argMax(t1.alarm_name,t1.alarm_id) AS policy_fragility_name,
    argMax(t1.rsp_success,t1.alarm_id) AS risk_fragility_rsp_success,
    toStartOfHour(t1.create_time) AS statistic_hour,
    now() AS create_time
FROM log_alarm t1
WHERE t1.policy_class = 'fragility' AND t1.create_time >= toStartOfHour(now() - INTERVAL 1 HOUR)
  AND t1.create_time < toStartOfHour(now())
GROUP BY t1.risk_id, statistic_hour
);