-- 创建API资源可刷新视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_api
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_api
EMPTY
AS (
   WITH (SELECT groupArray(toString(ip_dict_id)) FROM pg.t_dict_ip) AS dict_ip_ids
   SELECT
       t1.api_id,
       argMax(t1.api_name,t1.api_id) AS api_name,
       argMax(t1.api_method,t1.api_id) AS api_method,
       argMax(t1.api_path,t1.api_id) AS api_path,
       argMax(t1.app_id,t1.api_id) AS app_id,
       argMax(t1.api_life_cycle,t1.api_id) AS api_life_cycle,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.api_content_type,''))),t1.api_id) AS api_content_type,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.api_dest_domain,''))),t1.api_id) AS api_dest_domain,
       argMax(t1.api_visit_num,t1.api_id) AS api_visit_num,
       argMax(t1.api_risk_fragility_count,t1.api_id) AS api_risk_fragility_count,
       argMax(t1.discover_time,t1.api_id) AS discover_time,
       argMax(t1.last_active_time,t1.api_id) AS last_active_time,
       argMax(t1.last_relive_time,t1.api_id) AS last_relive_time,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.req_data_tag_name,''))),t1.api_id) AS req_data_tag_name,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.rsp_data_tag_name,''))),t1.api_id) AS rsp_data_tag_name,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.api_src_domain,''))),t1.api_id) AS api_src_domain,
       argMax(t1.api_no_repeat_data_volume,t1.api_id) AS api_no_repeat_data_volume,
       argMax(t1.api_class,t1.api_id) AS api_class,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.api_type,''))),t1.api_id) AS api_type,
       argMax(t1.is_depart_frontier,t1.api_id) AS is_depart_frontier,
       argMax(t1.is_depart_security_domain,t1.api_id) AS is_depart_security_domain,
       argMax(t1.is_scanning_assets,t1.api_id) AS is_scanning_assets,
       argMax(t1.ai_interpretation_is_api,t1.api_id) AS ai_interpretation_is_api,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.ai_interpretation_business_type,''))),t1.api_id) AS ai_interpretation_business_type,
       argMax(arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.ai_interpretation_business_data,''))),t1.api_id) AS ai_interpretation_business_data,
       arrayFilter(x->x IS NOT NULL AND x!=0,groupArray(t2.policy_fragility_id)) AS policy_fragility_id,
       arrayFilter(x->x IS NOT NULL AND empty(x)=0,groupArray(t2.policy_fragility_name)) AS policy_fragility_name,
       arrayFilter(x-> x IS NOT NULL AND x !=0,groupArray(t2.policy_fragility_level)) AS policy_fragility_level,
       -- 应用部署域是否为互联网
       (length(api_dest_domain) = 0 OR NOT hasAny(api_dest_domain,dict_ip_ids)) AS is_internet_api_dest_domain,
       -- 应用访问域是否为互联网
       (length(api_src_domain) = 0 OR NOT hasAny(api_src_domain,dict_ip_ids)) AS is_internet_api_src_domain
   FROM pg.t_res_api t1
            LEFT JOIN pg.t_risk_fragility t2 ON t2.api_id = t1.api_id AND t2.risk_fragility_curr_handle_status != 'excluded'
   GROUP BY t1.api_id
);