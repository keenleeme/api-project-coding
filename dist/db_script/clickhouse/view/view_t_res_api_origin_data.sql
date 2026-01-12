-- 创建API资源元数据同步物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_api_origin_data
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_api_origin_data
AS (
   SELECT
       api_id,
       splitByChar(',', sip) AS sip,
       splitByChar(',', rsp_code) AS rsp_code,
       create_time
   from pg.t_res_api_origin_data
);