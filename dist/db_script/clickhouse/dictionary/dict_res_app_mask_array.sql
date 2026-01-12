-- 查询某个应用下的所有api_segments_mask列表，排序时按照参数最少优先
CREATE DICTIONARY IF NOT EXISTS dict_res_app_mask_array
(
    `app_id`             Int64,
    `api_segments_masks` Array(Int64)
)
PRIMARY KEY app_id
SOURCE (POSTGRESQL(HOST '${dh}' PORT ${dp} USER '${du}' PASSWORD '${dw}' DB '${dn}'
           QUERY
           'WITH dedup AS (SELECT t1.app_id, t1.api_segments_mask AS mask, MIN(json_array_length(jsonb_path_query_array(t1.api_path_segments, ''$.keyvalue()'')::json)) AS sort_len FROM t_res_api t1 GROUP BY t1.app_id, t1.api_segments_mask) SELECT app_id, ARRAY_AGG(mask ORDER BY sort_len) AS api_segments_masks FROM dedup GROUP BY app_id'
        ))
LIFETIME (MIN 0 MAX 10)
LAYOUT (COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000));