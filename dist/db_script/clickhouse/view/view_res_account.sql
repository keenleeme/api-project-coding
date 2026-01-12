CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_account
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_account
AS
(
SELECT account_id,
       account_value,
       account_comment,
       account_life_cycle,
       app_id,
       req_data_tag_name,
       rsp_data_tag_name,
       discover_time,
       last_active_time,
       last_relive_time,
       is_depart_frontier,
       is_depart_security_domain,
       is_valid_login_user
FROM pg.t_res_account
    );