CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_fragility_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_fragility,view_t_res_app,view_t_res_api
SETTINGS refresh_retries  = 3
TO report_risk_fragility_distribution
-- EMPTY
AS (
	SELECT
		t1.risk_fragility_id::UInt64 AS risk_fragility_id,
		t1.policy_fragility_id AS policy_fragility_id,
		t1.policy_fragility_name AS policy_fragility_name,
		t1.policy_fragility_level AS policy_fragility_level,
		toUnixTimestamp(t1.discover_time) AS discover_time,
		toUnixTimestamp(t1.last_active_time) AS last_active_time,
		t3.api_id AS api_id,
		t2.app_status AS app_status,
		t3.api_path AS api_path,
		t2.app_id::Int64 AS app_id,
		t2.app_name_view AS app_name_view,
		t1.risk_fragility_curr_handle_status AS risk_fragility_curr_handle_status,
		t1.risk_fragility_rsp_success AS risk_fragility_rsp_success,
		t1.ai_interpretation_is_malicious AS ai_interpretation_is_malicious,
		t1.ai_interpretation_is_success AS ai_interpretation_is_success,
		arrayFilter(x -> x != '' and trimBoth(x) != '', t3.api_src_domain) AS api_src_domain_arr,
		arrayFilter(x -> x != '' and trimBoth(x) != '', t3.api_dest_domain) AS api_dest_domain_arr,
		arrayFilter(x -> x != '' and trimBoth(x) != '', t3.req_data_tag_name) AS req_data_tag_name_arr,
		arrayFilter(x -> x != '' and trimBoth(x) != '', t3.rsp_data_tag_name) AS rsp_data_tag_name_arr,
		length(arrayDistinct(arrayConcat(req_data_tag_name_arr, rsp_data_tag_name_arr))) AS api_data_tag_num,
		t3.api_visit_num api_visit_num,
		t3.api_no_repeat_data_volume,
		length(arrayIntersect((select array_agg(ip_dict_id::text) from t_dict_ip), api_src_domain_arr)) AS api_src_domain_num
	FROM t_risk_fragility t1
	LEFT JOIN t_res_app t2 ON t1.app_id = t2.app_id
	LEFT JOIN t_res_api t3 ON t1.api_id = t3.api_id
);