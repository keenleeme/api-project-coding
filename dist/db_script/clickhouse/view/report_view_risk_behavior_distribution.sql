CREATE MATERIALIZED VIEW
    IF NOT EXISTS report_view_risk_behavior_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_risk_behavior,view_t_risk_behavior_ip_port_relation,view_t_res_app,view_t_risk_behavior_res_api_relation,view_t_res_api,view_t_policy_behavior
SETTINGS refresh_retries  = 3
TO report_risk_behavior_distribution
-- EMPTY
AS (
	SELECT
		t1.risk_behavior_id::UInt64 AS risk_behavior_id,
		t1.policy_behavior_id AS policy_behavior_id,
		t1.policy_behavior_name AS policy_behavior_name,
		t1.policy_behavior_level AS policy_behavior_level,
		t1.risk_behavior_curr_handle_status AS risk_behavior_curr_handle_status,
		t4.app_id AS app_id,
		t4.app_name_view AS app_name_view,
		t4.app_status AS app_status,
		concat(t2.app_ip, '_', t2.app_port) AS dip_port,
        t7.api_id AS api_id,
        t7.api_path AS api_path,
        t5.policy_behavior_risk_type AS policy_behavior_risk_type,
		t1.risk_behavior_body_class AS risk_behavior_body_class,
		t1.risk_behavior_body_info AS risk_behavior_body_info,
	    JSONExtractString(risk_behavior_body_info, 'ip') AS risk_behavior_body_ip,
	    JSONExtractString(risk_behavior_body_info, 'accountName') AS risk_behavior_body_account_name,
		t1.ai_interpretation_analysis_conclusion AS ai_interpretation_analysis_conclusion,
		arrayFilter(x -> x != '' and trimBoth(x) != '', splitByChar(',', ifNull(t1.risk_behavior_req_data_tag_name, ''))) AS risk_behavior_req_data_tag_name_arr,
		arrayFilter(x -> x != '' and trimBoth(x) != '', splitByChar(',', ifNull(t1.risk_behavior_rsp_data_tag_name, ''))) AS risk_behavior_rsp_data_tag_name_arr,
		toUnixTimestamp(t1.discover_time) AS discover_time,
		toUnixTimestamp(t1.last_active_time) AS last_active_time
	FROM t_risk_behavior t1
	LEFT JOIN t_risk_behavior_ip_port_relation t2 ON t1.risk_behavior_id = t2.risk_behavior_id
	LEFT JOIN t_res_app t4 ON t2.app_id = t4.app_id
    LEFT JOIN t_policy_behavior t5 ON t1.policy_behavior_id = t5.policy_behavior_id
    LEFT JOIN t_risk_behavior_res_api_relation t6 ON t6.risk_behavior_id = t1.risk_behavior_id
    LEFT JOIN t_res_api t7 ON t7.api_id = t6.api_id
);