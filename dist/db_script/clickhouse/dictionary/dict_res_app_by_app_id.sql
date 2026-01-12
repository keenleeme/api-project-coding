-- 应用名称信息字典表，用于快速查询一条日志中app_id对应的应用名称
-- 支持应用多次合并情况下根据任意被合并的app_id查询当前合并后的最新应用名称，支持最大反推合并来源深度为100，
-- 即对应pg t_res_app中的app_id最大支持查询过去100次合并路径上的app_id，该限制为防止递归死循环
-- 支持应用未合并情况下根据app_id查询应用名称
CREATE DICTIONARY IF NOT EXISTS dict_res_app_by_app_id
(
    `app_id` Int64,
    `target_app_id` Int64,
    `app_domain` String,
    `app_name` String
)
    PRIMARY KEY app_id
SOURCE (POSTGRESQL(HOST '${dh}' PORT ${dp} USER '${du}' PASSWORD '${dw}' DB '${dn}'
QUERY 'WITH RECURSIVE app_merge_tree AS (
    SELECT app_id AS src_app_id, app_id AS target_app_id, app_domain AS target_app_domain, app_name_view as target_app_name, 1 AS level
    FROM t_res_app
    UNION ALL
    SELECT t1.src_app_id,t2.target_app_id,t2.target_app_domain, t2.target_app_name,t2.level + 1
    FROM t_res_app_merge_record_log t1 JOIN app_merge_tree t2 ON t2.src_app_id = t1.target_app_id AND t2.level < 100)
    SELECT src_app_id AS app_id, target_app_id, target_app_domain AS app_domain, target_app_name AS app_name FROM app_merge_tree'))
LIFETIME(MIN 0 MAX 10)
LAYOUT(COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000));
