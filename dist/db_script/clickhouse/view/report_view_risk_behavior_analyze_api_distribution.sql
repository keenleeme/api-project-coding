CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_risk_behavior_analyze_api_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries = 3
APPEND
TO report_risk_behavior_analyze_api_distribution AS
SELECT
    t1.risk_id As risk_behavior_id,
    t2.api_id,
    t2.dip,
    t2.dport,
    COUNT(0) AS risk_behavior_api_visit_num,
    toStartOfHour(t2.create_time)AS create_time,
    toUnixTimestamp(toStartOfHour(t2.event_time_fmt)) AS event_time
FROM (
SELECT arrayJoin(audit_id_all) AS audit_id,
    risk_id
FROM log_alarm
WHERE policy_class = 'behavior' AND event_time_fmt >= toStartOfHour(now() - INTERVAL 1 HOUR ) AND event_time_fmt < toStartOfHour(now())
     )t1
JOIN log_audit t2 ON t2.audit_id = t1.audit_id AND t2.event_time_fmt >= toStartOfHour(now() - INTERVAL 25 HOUR) AND t2.event_time_fmt < toStartOfHour(now())
GROUP BY create_time,event_time,t2.dip,t2.dport,t1.risk_id,t2.api_id;