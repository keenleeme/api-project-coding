-- create_time用于更新定时任务上报数据时间游标，不可删除，不可添加任何语法以及函数更改create_time字段的值内容
SELECT
    t1.app_id AS app_id,
    COALESCE(t1.app_name_view,'') AS app_name,
    COALESCE(t1.app_main_class,'') AS app_main_class,
    COALESCE(t1.app_sub_class,'') AS app_sub_class,
    COALESCE(t1.app_domain,'') AS app_domain,
    unnest(t1.app_ip_port) AS app_ip_port,
    to_char(t1.discover_time,'YYYY-MM-DD HH24:MI:SS') AS discover_time,
    CASE WHEN array_length(t1.app_ip_port,1) = 1 THEN 0 ELSE 1 END AS is_merged_app,
    t1.create_time AS create_time
FROM t_res_app t1
WHERE t1.create_time > '#{p}'
ORDER BY t1.create_time ASC;