-- 函数：api_path_segments转数组
CREATE FUNCTION IF NOT EXISTS func_api_path_segments_to_array AS api_path_segments -> arrayMap(i -> api_path_segments[toString(i)], range(length(mapKeys(api_path_segments))));

-- 函数：根据api_segments_mask把api_path_segments数组去掉参数位
CREATE FUNCTION IF NOT EXISTS func_api_path_no_param_array AS (api_path_segments_array, api_segments_mask) -> arrayMap(i -> if(bitAnd(api_segments_mask, bitShiftLeft(1, i - 1)) > 0, '/' || api_path_segments_array[i], ''), arrayEnumerate(api_path_segments_array));

-- 函数：根据审计日志信息、api_segments_mask计算api_hash
CREATE FUNCTION IF NOT EXISTS func_get_api_hash_by_mask AS (app_id, http_method, api_path_segments, api_segments_mask) ->
if(
    api_segments_mask = -1,
    toInt64(xxh3(concat(toString(app_id), http_method, arrayStringConcat(func_api_path_no_param_array(func_api_path_segments_to_array(api_path_segments), api_segments_mask))))),
    toInt64(xxh3(concat(toString(app_id), http_method, toString(length(mapKeys(api_path_segments))), arrayStringConcat(func_api_path_no_param_array(func_api_path_segments_to_array(api_path_segments), api_segments_mask)), toString(api_segments_mask))))
);
-- 函数：根据审计日志信息计算api_hash数组
CREATE FUNCTION IF NOT EXISTS func_get_api_hash_array AS (app_id, http_method, api_path_segments) -> arrayMap(api_segments_mask -> func_get_api_hash_by_mask(app_id, http_method, api_path_segments, api_segments_mask), dictGetOrDefault('dict_res_app_mask_array', 'api_segments_masks', app_id, []));

-- 函数：根据审计日志信息计算api_id数组
CREATE FUNCTION IF NOT EXISTS func_get_api_id_array AS (app_id, http_method, api_path_segments) -> arrayMap(api_hash -> dictGetOrDefault('dict_res_api_by_hash', 'api_id', tuple(toInt64(app_id), toInt64(api_hash)), 0), func_get_api_hash_array(app_id, http_method, api_path_segments));

-- 函数：根据审计日志信息计算api_id，如果未匹配则为0
CREATE FUNCTION IF NOT EXISTS func_get_api_id AS (app_id, http_method, api_path_segments) -> arrayFirst(api_id -> api_id  != 0, func_get_api_id_array(app_id, http_method, api_path_segments));
