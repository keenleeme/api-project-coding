CREATE MATERIALIZED VIEW
IF NOT EXISTS view_t_risk_behavior_res_api_relation
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries = 3
TO t_risk_behavior_res_api_relation
AS (
  SELECT
    risk_behavior_res_api_relation_id,
    risk_behavior_id::UInt64 AS risk_behavior_id,
    api_id,
    create_time,
    update_time,
    deleted
  FROM pg.t_risk_behavior_res_api_relation
);