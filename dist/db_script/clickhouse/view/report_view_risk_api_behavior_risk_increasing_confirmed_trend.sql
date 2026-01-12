CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_api_behavior_risk_increasing_confirmed_trend
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO report_risk_api_behavior_risk_increasing_confirmed_trend
-- EMPTY
AS (
	SELECT
	  app_id,
	  sum(increasing_num) trend_value,
      toUnixTimestamp(toStartOfInterval(statistics_date, INTERVAL 1 HOUR)) AS trend_time
    FROM pg.t_risk_behavior_confirmed_num_record
    GROUP BY trend_time,app_id
);