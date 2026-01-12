CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_behavior
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_behavior,view_t_risk_behavior_ip_port_relation
SETTINGS refresh_retries  = 3
TO report_risk_behavior
-- EMPTY
AS (
SELECT
    t2.app_id, t1.policy_behavior_name, t1.policy_behavior_level,
    CAST(risk_behavior_body_info, 'TEXT') AS risk_behavior_body_info,
    risk_behavior_body_class,
    toUnixTimestamp(toStartOfInterval(discover_time, toIntervalHour(1))) AS discover_time,
	toUnixTimestamp(toStartOfInterval(last_active_time, toIntervalHour(1))) AS last_active_time,
	countDistinct(t1.risk_behavior_id) AS risk_policy_num
FROM t_risk_behavior AS t1
LEFT JOIN t_risk_behavior_ip_port_relation AS t2 ON t2.risk_behavior_id = t1.risk_behavior_id
WHERE (t1.risk_behavior_curr_handle_status != 'excluded')
GROUP BY app_id, policy_behavior_name, policy_behavior_level, risk_behavior_body_info, risk_behavior_body_class, discover_time, last_active_time
);