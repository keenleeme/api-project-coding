CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_app_file_relate
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_app_file_relate
-- EMPTY
AS (
    SELECT
    id,
    app_id,
    file_res_id
    FROM pg.t_res_app_file_relate
);
