-- 创建API资源元数据统计记录表
CREATE TABLE IF NOT EXISTS t_res_api_origin_data_hourly_statistics (
    `api_id` 		 UInt64,
    `statistic_hour` DateTime64,
    `sip`            Array(String),
    `rsp_code`       Array(String),
    `update_time`    DateTime64(6) DEFAULT now()
) ENGINE = MergeTree()
      ORDER BY (api_id, statistic_hour)
      TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR;