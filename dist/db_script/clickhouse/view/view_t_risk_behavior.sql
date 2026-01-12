-- 创建行为风险可刷新视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS view_t_risk_behavior
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_risk_behavior
AS (
  SELECT
    risk_behavior_id::UInt64 AS risk_behavior_id,
    alarm_id::UInt64 AS alarm_id,
    policy_behavior_id,
    policy_behavior_name,
    policy_behavior_level,
    risk_behavior_body_info,
    risk_behavior_body_class,
    risk_behavior_hit_num,
    risk_behavior_data_tag_num,
    risk_behavior_req_data_tag_name,
    risk_behavior_rsp_data_tag_name,
    risk_behavior_sip_region_name,
    risk_behavior_curr_handle_status,
    discover_time,
    last_active_time,
    ai_interpretation_analysis_conclusion
  FROM pg.t_risk_behavior
);