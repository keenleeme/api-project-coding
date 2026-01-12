-- 行为风险性分析可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_risk_behavior_analyze
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO report_risk_behavior_analyze AS
SELECT
    t2.risk_id AS risk_behavior_id,
    t1.sip AS sip,
    COUNT(0) AS risk_behavior_num,
    SUM(coalesce(t1.file_download_num,0)) AS file_download_num,
    SUM(coalesce(t1.file_upload_num,0)) AS file_upload_num,
    SUM(coalesce(t1.data_tag_num,0)) AS data_tag_num,
    argMax(t1.sip_region_name,t1.audit_id) AS sip_region_name,
    t1.login_user,
    t1.user_agent,
    t1.app_id,
    t1.api_id,
    t1.is_api_audit,
    toStartOfHour(t1.create_time) AS create_time,
    toUnixTimestamp(toStartOfHour(t1.event_time_fmt)) AS event_time
FROM (
    SELECT
        arrayJoin(audit_id_all) AS audit_id,
        risk_id
    FROM log_alarm
    WHERE policy_class = 'behavior'
    AND event_time_fmt BETWEEN toStartOfHour(now() - INTERVAL 1 HOUR) AND toStartOfHour(now())
     ) t2
JOIN log_audit t1 ON t2.audit_id = t1.audit_id AND t1.event_time_fmt >= toStartOfHour(now() - INTERVAL 25 HOUR) AND t1.event_time_fmt < toStartOfHour(now())
GROUP BY t1.is_api_audit,create_time,event_time,risk_behavior_id,sip,t1.login_user,t1.user_agent,t1.app_id,t1.api_id;
