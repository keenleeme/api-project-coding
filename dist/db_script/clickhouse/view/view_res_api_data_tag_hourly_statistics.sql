-- 创建API资源数据标签内容定时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_res_api_data_tag_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_res_api_data_tag_hit_log_hourly_statistics
AS
(
    SELECT
        api_id,
        toStartOfHour(create_time) AS statistic_hour,
        groupUniqArrayArrayMap(data_tag_hit_details) AS res_api_data_tag_hit_detail,
        now() AS update_time
    FROM log_audit t1
    WHERE is_api_audit = 1
    AND proto_app IN('http','websocket','http2/grpc','http2')
    AND create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND create_time < toStartOfHour(now())
    GROUP BY api_id, toStartOfHour(create_time)
    ORDER BY api_id, toStartOfHour(create_time) DESC
);