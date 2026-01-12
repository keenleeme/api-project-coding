-- 创建应用资源可刷新视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_app
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_app
-- EMPTY
AS (
WITH (SELECT groupArray(toString(ip_dict_id)) FROM pg.t_dict_ip) AS dict_ip_ids
SELECT
    t1.app_id,
    t1.app_name,
    t1.app_name_user,
    t1.app_name_view,
    t1.app_ip_port,
    arrayFilter(x -> x != '' AND x IS NOT NULL, splitByChar(',',coalesce(t1.proto_app,''))) AS proto_app,
    t1.app_main_class,
    t1.app_sub_class,
    t1.app_life_cycle,
    t1.app_domain,
    arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.app_dest_domain,''))) AS app_dest_domain,
    arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.app_src_domain,''))) AS app_src_domain,
    t1.app_visit_num,
    t1.discover_time,
    t1.last_active_time,
    t1.last_relive_time,
    arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.req_data_tag_name,''))) AS req_data_tag_name,
    arrayFilter(x -> x != '' AND x IS NOT NULL,splitByChar(',',coalesce(t1.rsp_data_tag_name,''))) AS rsp_data_tag_name,
    t1.app_status,
    t1.is_depart_frontier,
    t1.is_depart_security_domain,
    t1.is_scanning_assets,
    t1.url_prefix,
    t1.split_src_app_id,
    t1.llm_audit_enable,
    t1.llm_type,
    -- 应用部署域是否为互联网
    (length(app_dest_domain) = 0 OR NOT hasAny(app_dest_domain,dict_ip_ids)) AS is_internet_app_dest_domain,
    -- 应用访问域是否为互联网
    (length(app_src_domain) = 0 OR NOT hasAny(app_src_domain,dict_ip_ids)) AS is_internet_app_src_domain,
    -- 应用关联的非扫描API数量
    coalesce(t2.api_num,0) AS api_num,
    -- 应用关联的扫描API数量
    coalesce(t2.api_scanning_num,0) AS api_scanning_num
FROM pg.t_res_app t1
LEFT JOIN (
    SELECT
      t1.app_id,
     COUNT(DISTINCT t2.api_id) FILTER (WHERE t2.is_scanning_assets = 0) AS api_num,
     COUNT(DISTINCT t2.api_id) FILTER (WHERE t2.is_scanning_assets = 1) AS api_scanning_num
    FROM pg.t_res_app t1
    LEFT JOIN pg.t_res_api t2 ON t2.app_id = t1.app_id
    GROUP BY t1.app_id
) t2 ON t2.app_id = t1.app_id
);
