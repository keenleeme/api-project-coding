-- 创建API资源元数据定时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_res_api_origin_data_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_res_api_origin_data_hourly_statistics
AS
(
    SELECT
        api_id,
        toStartOfHour(create_time) AS statistic_hour,
        arrayFilter(x -> notEmpty(x), groupUniqArray(sip)) AS sip,
        arrayFilter(x -> notEmpty(x), groupUniqArray(rsp_code)) AS rsp_code
    FROM log_audit t1
    WHERE is_api_audit = 1
    AND proto_app IN('http','websocket','http2/grpc','http2')
    AND create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND create_time < toStartOfHour(now())
    GROUP BY api_id, toStartOfHour(create_time)
    ORDER BY api_id, toStartOfHour(create_time) DESC
);