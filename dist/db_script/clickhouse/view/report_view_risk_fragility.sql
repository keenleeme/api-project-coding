CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_fragility
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_fragility
SETTINGS refresh_retries  = 3
TO report_risk_fragility
-- EMPTY
AS (
SELECT
    app_id, api_id, policy_fragility_level, policy_fragility_name,
    toUnixTimestamp(toStartOfInterval(discover_time, toIntervalHour(1))) AS discover_time,
	toUnixTimestamp(toStartOfInterval(last_active_time, toIntervalHour(1))) AS last_active_time,
	countDistinct(risk_fragility_id) AS risk_policy_num,
	sum(multiIf(risk_fragility_curr_handle_status = 'repaired',1,0)) AS risk_policy_repaired_num
    FROM t_risk_fragility
    WHERE risk_fragility_curr_handle_status != 'excluded'
    GROUP BY app_id, api_id, policy_fragility_level, policy_fragility_name, discover_time, last_active_time
);