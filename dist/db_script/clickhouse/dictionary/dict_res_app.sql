-- 应用信息字典，用于快速查询一条日志对应的应用ID与名称
CREATE DICTIONARY IF NOT EXISTS dict_res_app
    (
    `app_ip` String,
    `app_port` UInt16,
    `app_id` Int64,
    `app_name` String,
    `app_domain` String
    )
    PRIMARY KEY app_ip, app_port
    SOURCE (POSTGRESQL(HOST '${dh}' PORT ${dp} USER '${du}' PASSWORD '${dw}' DB '${dn}'
QUERY 'SELECT t1.app_ip, t1.app_port, t1.app_id, COALESCE(CASE WHEN t2.app_name_user IS NULL OR t2.app_name_user = '''' THEN t2.app_name ELSE t2.app_name_user END, '''') AS app_name, t2.app_domain FROM t_res_app_ip_port_relation t1 JOIN t_res_app t2 ON t1.app_id = t2.app_id ORDER BY t2.discover_time DESC'
))
LIFETIME(MIN 0 MAX 10)
LAYOUT(COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000));
