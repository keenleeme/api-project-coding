CREATE TABLE IF NOT EXISTS t_res_api_data_tag_hit_log_hourly_statistics (
    `api_id` 		 						 UInt64,
    `statistic_hour` 						 DateTime64,
    `res_api_data_tag_hit_detail`            Map(LowCardinality(String), Array(String)),
    `update_time`    						 DateTime64(6) DEFAULT now()
) ENGINE = MergeTree()
  ORDER BY (api_id, statistic_hour)
  TTL toStartOfHour(statistic_hour) + INTERVAL 48 HOUR;