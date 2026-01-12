-- 创建API资源数据标签内容统计记录表
CREATE TABLE IF NOT EXISTS t_res_api_data_tag_hit_log (
    `api_id`      			      UInt64,
    `res_api_data_tag_hit_detail` Map(String, String),
    `create_time`                 DateTime64(6),
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8
) ENGINE ReplacingMergeTree
  ORDER BY (api_id);