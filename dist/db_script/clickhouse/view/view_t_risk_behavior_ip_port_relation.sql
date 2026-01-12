
CREATE MATERIALIZED VIEW
IF NOT EXISTS view_t_risk_behavior_ip_port_relation
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_risk_behavior_ip_port_relation
AS (
  SELECT
    risk_behavior_ip_port_relation_id,
    risk_behavior_id::UInt64 AS risk_behavior_id,
    app_id,
    app_ip,
    app_port
  FROM pg.t_risk_behavior_ip_port_relation
);