CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_api_fragility_risk_increasing_repaired_trend
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO report_risk_api_fragility_risk_increasing_repaired_trend
-- EMPTY
AS (
SELECT
    sum(increasing_num) trend_value,
    app_id,
    toUnixTimestamp(toStartOfInterval(statistics_date, INTERVAL 1 HOUR)) trend_time
    FROM pg.t_risk_fragility_repaired_num_record
    GROUP BY trend_time,app_id
);