-- 创建应用资源小时统计表
CREATE TABLE IF NOT EXISTS t_res_app_hourly_statistics
(
    `app_id`                    Int64,
    -- 原生app_id，默认情况下和app_id一致，应用合并时会修改app_id，raw_app_id始终保持不变
    `raw_app_id`                Int64,
    `statistic_hour`            DateTime64,
    `app_name`                  String,
    `app_ip_port`               Array(String),
    `proto_app`                 Array(String),
    `app_dest_domain`           Array(String),
    `app_src_domain`            Array(String),
    `req_data_tag_name`         Array(String),
    `rsp_data_tag_name`         Array(String),
    `app_visit_num`             UInt64,
    `last_active_time`          DateTime64(6),
    `is_scanning_assets`        UInt8,
    `is_depart_frontier`        UInt8,
    `is_depart_security_domain` UInt8,
    `create_time`               DateTime64(6),
    `update_time`               DateTime64(6) DEFAULT now()
) ENGINE = ReplacingMergeTree
-- raw_app_id、statistic_hour排序字段加ReplacingMergeTree引擎，确保ck重启同一小时内反复统计，能通过FINAL语法去重，数据不会重复统计，并且避免更改app_id后ck自动删除数据
ORDER BY (raw_app_id, statistic_hour)
TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR
SETTINGS enable_block_number_column = 1, enable_block_offset_column = 1;