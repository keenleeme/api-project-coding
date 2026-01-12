
CREATE MATERIALIZED VIEW
IF NOT EXISTS view_t_risk_fragility
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_risk_fragility
AS (
  SELECT
    t1.risk_fragility_id::UInt64 as risk_fragility_id,
    t1.app_id,
    t1.api_id,
    t1.policy_fragility_id,
    t1.policy_fragility_name,
    t1.policy_fragility_level,
    t1.discover_time,
    t1.last_active_time,
    t1.risk_fragility_curr_handle_status,
    t2.api_class,
    t1.ai_interpretation_is_malicious,
    t1.ai_interpretation_is_success,
    t1.risk_fragility_rsp_success
  FROM pg.t_risk_fragility t1
  LEFT JOIN pg.t_res_api t2 ON t2.api_id = t1.api_id
);