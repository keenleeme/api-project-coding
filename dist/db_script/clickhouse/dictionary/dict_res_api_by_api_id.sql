CREATE DICTIONARY IF NOT EXISTS dict_res_api_by_api_id
(
    `api_id` UInt64,
    `target_api_id` UInt64,
    `api_method` String,
    `api_path` String
)
    PRIMARY KEY api_id
SOURCE (POSTGRESQL(HOST '${dh}' PORT ${dp} USER '${du}' PASSWORD '${dw}' DB '${dn}'
QUERY 'WITH RECURSIVE api_merge_tree AS (
    SELECT
        api_id AS src_api_id,
        api_id AS target_api_id,
        api_path AS target_api_path,
        api_method AS target_api_method,
        1 AS level
    FROM t_res_api

    UNION ALL

    SELECT
        t1.src_api_id,
        t2.target_api_id,
        t2.target_api_path,
        t2.target_api_method,
        t2.level + 1 AS level
        FROM t_res_api_merge_log t1
        JOIN api_merge_tree t2 ON t2.src_api_id = t1.target_api_id AND t2.level < 10
)
SELECT
    src_api_id AS api_id,
    target_api_id,
    target_api_method AS api_method,
    target_api_path AS api_path
FROM api_merge_tree'))
LIFETIME(MIN 0 MAX 10)
LAYOUT(COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000));
