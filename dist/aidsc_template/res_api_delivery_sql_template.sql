-- create_time用于更新定时任务上报数据时间游标，不可删除，不可添加任何语法以及函数更改create_time字段的值内容
SELECT
    t1.api_id AS api_id,
    COALESCE(t1.api_method,'') AS api_method,
    COALESCE(t1.api_name,'') AS api_name,
    COALESCE(t1.api_path,'') AS api_path,
    t1.app_id AS app_id,
    COALESCE(t2.app_domain,'') AS app_domain,
    COALESCE(t2.app_name_view,'') AS app_name,
    to_char(t1.discover_time,'YYYY-MM-DD HH24:MI:SS') AS discover_time,
    t1.req_data_tag_name AS req_data_tag_name,
    t1.rsp_data_tag_name AS rsp_data_tag_name,
    CASE WHEN api_param_config IS NULL or jsonb_array_length(api_param_config) = 0 THEN 0 ELSE 1 END AS is_merged_api,
    t1.create_time AS create_time
FROM t_res_api t1
JOIN t_res_app t2 ON t2.app_id = t1.app_id
WHERE t1.create_time > '#{p}'
ORDER BY t1.create_time ASC;