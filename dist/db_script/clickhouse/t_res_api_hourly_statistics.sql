-- 创建API资源小时统计表
CREATE TABLE IF NOT EXISTS t_res_api_hourly_statistics
(
    `api_id`                    UInt64,
    -- 原生api_id，默认情况下和api_id一致，API合并时会修改api_id，raw_api_id始终保持不变
    `raw_api_id`                UInt64,
    `statistic_hour`            DateTime64,
    `api_content_type`          Array(String),
    `api_dest_domain`           Array(String),
    `api_src_domain`            Array(String),
    `api_visit_num`             Nullable(Int64),
    `last_active_time`          Nullable(DateTime64(6)),
    `req_data_tag_name`         Array(String),
    `rsp_data_tag_name`         Array(String),
    `api_no_repeat_data_volume` Int64,
    `api_type`                  Array(String),
    `is_depart_frontier`        Int16,
    `is_depart_security_domain` Int16,
    `is_scanning_assets`        Int16,
    `update_time`               DateTime64(6) DEFAULT now()
) ENGINE = ReplacingMergeTree
-- raw_api_id、statistic_hour排序字段加ReplacingMergeTree引擎，确保ck重启同一小时内反复统计，能通过FINAL语法去重，数据不会重复统计，并且避免更改api_id后ck自动删除数据
ORDER BY (raw_api_id, statistic_hour)
TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR
SETTINGS enable_block_number_column = 1, enable_block_offset_column = 1;