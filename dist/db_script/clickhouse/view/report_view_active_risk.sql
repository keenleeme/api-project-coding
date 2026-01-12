CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_active_risk
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO report_active_risk
-- EMPTY
AS (
	select DISTINCT app_id, risk_id, alarm_level, policy_class,
	COUNT(*) AS risk_num,
	toUnixTimestamp(toStartOfInterval(event_time_fmt, INTERVAL 1 HOUR)) AS event_time
	from log_alarm
	where create_time >= formatDateTime(now() - INTERVAL 1 HOUR, '%Y-%m-%d %H:00:00')
	AND create_time < formatDateTime(now(), '%Y-%m-%d %H:00:00')
	group by app_id, risk_id, alarm_level, policy_class, event_time
);