-- 物化视图：把kafka中的系统资源使用信息入库
CREATE MATERIALIZED VIEW IF NOT EXISTS  kafka_consumer_system_resource TO system_resource
 (
    `event_time` UInt64 ,
    `cpu_usage_rate` Float32,
    `memory_usage_rate` Float32,
    `swap_usage_rate` Float32,
    `disk_usage_rate` Float32,
    `disk_write_speed` Float32,
    `disk_read_speed` Float32,
    `net_send_speed` Float32,
    `net_recv_speed` Float32,
    `http_audit_speed` Float32,
    `https_audit_speed` Float32,
    `eng_aud_load` Float32,
    `net_send_speed_detail` Map(LowCardinality(String),
 Float32),
    `net_recv_speed_detail` Map(LowCardinality(String),
 Float32)
) AS
SELECT
    event_time as event_time,
    cpu_usage_rate as cpu_usage_rate,
    memory_usage_rate as memory_usage_rate,
    swap_usage_rate as swap_usage_rate,
    disk_usage_rate as disk_usage_rate,
    disk_write_speed as disk_write_speed,
    disk_read_speed as disk_read_speed,
    net_send_speed as net_send_speed,
    net_recv_speed as net_recv_speed,
    http_audit_speed as http_audit_speed,
    https_audit_speed as https_audit_speed,
    eng_aud_load as eng_aud_load,
    net_send_speed_detail as net_send_speed_detail,
    net_recv_speed_detail as net_recv_speed_detail
FROM kafka_system_resource;
