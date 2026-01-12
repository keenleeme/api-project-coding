-- 创建API资源数据标签内容小时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_api_data_tag_hit_log
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_api_data_tag_hit_log
AS (
   SELECT
       api_id,
       JSONExtract(res_api_data_tag_hit_detail, 'Map(String, String)') AS res_api_data_tag_hit_detail,
       create_time
   from pg.t_res_api_data_tag_hit_log
);