CREATE MATERIALIZED VIEW
IF NOT EXISTS view_t_policy_behavior
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries = 3
TO t_policy_behavior
AS (
  SELECT
    policy_behavior_id,
    policy_behavior_name,
    policy_behavior_status,
    policy_behavior_source,
    policy_behavior_desc,
    policy_behavior_level,
    policy_behavior_body,
    policy_behavior_api,
    policy_behavior_notification,
    policy_behavior_check_rule,
    policy_behavior_ignore_rule,
    policy_behavior_protocol,
    policy_behavior_log_type,
    policy_behavior_type,
    policy_behavior_risk_type,
    create_time,
    update_time,
    deleted
  FROM pg.t_policy_behavior
);