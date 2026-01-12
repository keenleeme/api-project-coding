-- 首页 脆弱性风险分布可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_risk_fragility_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_fragility
SETTINGS refresh_retries  = 3
TO report_front_page_risk_fragility_distribution
AS (
SELECT
    t1.policy_fragility_id AS policy_id,
    t1.policy_fragility_name AS alarm_name,
    COUNT(0) AS alarm_num
FROM t_risk_fragility t1
WHERE t1.risk_fragility_curr_handle_status != 'excluded'
GROUP BY policy_id,alarm_name
ORDER BY alarm_num DESC
);