-- 创建应用资源小时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_res_app_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_res_app_hourly_statistics
AS
(
	SELECT
	    app_id,
	    app_id AS raw_app_id,
	    statistic_hour,
	    app_ip_port,
	    arrayStringConcat(arrayFilter(x -> notEmpty(x), app_name_array), ',') AS app_name,
	    arrayFilter(x -> notEmpty(x), req_data_tag_name_array) AS req_data_tag_name,
	    arrayFilter(x -> notEmpty(x), rsp_data_tag_name_array) AS rsp_data_tag_name,
	    arrayFilter(x -> notEmpty(x), app_dest_domain) AS app_dest_domain,
	    arrayFilter(x -> notEmpty(x), app_src_domain) AS app_src_domain,
	    app_visit_num,
	    arrayFilter(x -> notEmpty(x), proto_app_array) AS proto_app,
	    last_active_time,
	    is_scanning_assets,
	    is_depart_frontier,
	    is_depart_security_domain,
	    update_time
	FROM (
	    SELECT
	        app_id AS app_id,
	        toStartOfHour(create_time) AS statistic_hour,
	        groupUniqArray(toString(dip_port)) as app_ip_port,
	        arrayFilter(x->notEmpty(x), groupUniqArray(app_name)) AS app_name_array,
	        groupUniqArray(dictGetIpDictId(dip)) AS app_dest_domain,
	        groupUniqArray(dictGetIpDictId(sip)) AS app_src_domain,
	        groupUniqArrayArray(req_data_tag_name_all) AS req_data_tag_name_array,
	        groupUniqArrayArray(rsp_data_tag_name_all) AS rsp_data_tag_name_array,
	        countIf(proto_app != 'websocket') AS app_visit_num,
	        groupUniqArray(proto_app) AS proto_app_array,
	        max(event_time_fmt) AS last_active_time,
	        case when countIf(rsp_success = 0) > 0 then 0 else 1 end AS is_scanning_assets,
	        max(is_depart_frontier) AS is_depart_frontier,
	        max(is_depart_security_domain) AS is_depart_security_domain,
	        now() as update_time
	    FROM log_audit
	    WHERE create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND create_time < toStartOfHour(now())
	    GROUP BY app_id, toStartOfHour(create_time)
	    ORDER BY app_id, toStartOfHour(create_time) DESC
	) subquery
);