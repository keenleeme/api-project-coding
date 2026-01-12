
-- kafka主题：system_resource
CREATE TABLE IF NOT EXISTS kafka_system_resource
(
    `event_time` UInt64 ,
    `cpu_usage_rate` Float32 ,
    `memory_usage_rate` Float32 ,
    `swap_usage_rate` Float32 ,
    `disk_usage_rate` Float32 ,
    `disk_write_speed` Float32 ,
    `disk_read_speed` Float32 ,
    `net_send_speed` Float32 ,
    `net_recv_speed` Float32 ,
    `http_audit_speed` Float32 ,
    `https_audit_speed` Float32 ,
    `eng_aud_load` Float32 CODEC(Gorilla),
    `net_send_speed_detail` Map(LowCardinality(String), Float32),
    `net_recv_speed_detail` Map(LowCardinality(String), Float32)
)
ENGINE = Kafka
SETTINGS kafka_broker_list = '127.0.0.1:55004',
 kafka_topic_list = 'system.resource',
 kafka_group_name = 'clickhouse',
 kafka_format = 'JSONEachRow',
 kafka_skip_broken_messages = 819200,
 kafka_num_consumers = ${other_consumer_count};
