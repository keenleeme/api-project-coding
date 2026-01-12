-- 创建API资源原始数据CK同步表
CREATE TABLE IF NOT EXISTS t_res_api_origin_data
(
    `api_id`      UInt64,
    `sip`         Array(String),
    `rsp_code`    Array(String),
    `create_time` DateTime64(6),
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8
) ENGINE ReplacingMergeTree
      ORDER BY (api_id);