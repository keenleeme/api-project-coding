-- 根据应用ID、API Hash，查找api_id
CREATE DICTIONARY IF NOT EXISTS dict_res_api_by_hash
(
    `app_id` Int64,
    `api_hash` Int64,
    `api_id` UInt64
)
PRIMARY KEY (app_id, api_hash)
SOURCE (POSTGRESQL(HOST '${dh}' PORT ${dp} USER '${du}' PASSWORD '${dw}' DB '${dn}'
           QUERY 'SELECT t1.app_id, t1.api_hash, t1.api_id FROM t_res_api t1'
        ))
LIFETIME(MIN 0 MAX 10)
LAYOUT(COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000));