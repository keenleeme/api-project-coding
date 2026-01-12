-- 创建应用资源小时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_res_api_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_res_api_hourly_statistics
AS
(
    SELECT
        api_id,
        api_id AS raw_api_id,
        toStartOfHour(create_time) AS statistic_hour,
        arrayFilter(x -> notEmpty(x), groupUniqArrayArray(req_data_tag_name_all)) AS req_data_tag_name,
        arrayFilter(x -> notEmpty(x), groupUniqArrayArray(rsp_data_tag_name_all)) AS rsp_data_tag_name,
        arrayFilter(x -> notEmpty(x), groupUniqArray(dictGetIpDictId(dip))) AS api_dest_domain,
        groupUniqArray(dictGetIpDictId(sip)) AS api_src_domain,
        max(event_time_fmt) AS last_active_time,
        arrayFilter(x -> notEmpty(x), groupUniqArrayArray(splitByChar(',',api_type))) AS api_type,
        count() AS api_visit_num,
        arrayFilter(x -> notEmpty(x), groupUniqArray(parseContentType(content_type))) AS api_content_type,
        case when countIf(rsp_success = 0) > 0 then 0 else 1 end AS is_scanning_assets,
        max(is_depart_frontier) AS is_depart_frontier,
        max(is_depart_security_domain) AS is_depart_security_domain,
        now() AS update_time
    FROM log_audit
    WHERE is_api_audit = 1
    AND proto_app IN('http','websocket','http2/grpc','http2')
    AND create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND create_time < toStartOfHour(now())
    GROUP BY api_id, toStartOfHour(create_time)
    ORDER BY api_id, toStartOfHour(create_time) DESC
);