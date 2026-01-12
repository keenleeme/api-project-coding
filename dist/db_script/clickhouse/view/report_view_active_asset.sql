CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_active_asset
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO report_active_asset
-- EMPTY
AS (
	select DISTINCT app_id, api_id, is_api_audit, login_user,
	toUnixTimestamp(toStartOfInterval(event_time_fmt, INTERVAL 1 HOUR)) AS event_time
	from log_audit
	where create_time >= formatDateTime(now() - INTERVAL 1 HOUR, '%Y-%m-%d %H:00:00')
	AND create_time < formatDateTime(now(), '%Y-%m-%d %H:00:00')
);