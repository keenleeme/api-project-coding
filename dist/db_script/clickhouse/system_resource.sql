-- 系统资源使用信息表
CREATE TABLE IF NOT EXISTS system_resource
(
    `event_time` UInt64 COMMENT '事件时间' CODEC(DoubleDelta),
    `cpu_usage_rate` Float32 COMMENT 'cpu使用率' CODEC(Gorilla),
    `memory_usage_rate` Float32 COMMENT '内存使用率' CODEC(Gorilla),
    `swap_usage_rate` Float32 COMMENT 'swap使用率' CODEC(Gorilla),
    `disk_usage_rate` Float32 COMMENT '磁盘空间的使用率' CODEC(Gorilla),
    `disk_write_speed` Float32 COMMENT '磁盘写速度' CODEC(Gorilla),
    `disk_read_speed` Float32 COMMENT '磁盘读速度' CODEC(Gorilla),
    `net_send_speed` Float32 COMMENT '网卡发送速度(总)' CODEC(Gorilla),
    `net_recv_speed` Float32 COMMENT '网卡接收速度(总)' CODEC(Gorilla),
    `http_audit_speed` Float32 COMMENT 'http审计日志速度' CODEC(Gorilla),
    `https_audit_speed` Float32 COMMENT 'https审计日志速度' CODEC(Gorilla),
    `eng_aud_load` Float32 COMMENT '负载' CODEC(Gorilla),
    `net_send_speed_detail` Map(LowCardinality(String), Float32) COMMENT '各网卡发送速度',
    `net_recv_speed_detail` Map(LowCardinality(String), Float32) COMMENT '各网卡接收速度',
    `net_intf_names` Array(LowCardinality(String)) MATERIALIZED arrayDistinct(arrayFlatten([mapKeys(net_send_speed_detail), mapKeys(net_recv_speed_detail)]))
    )
    ENGINE = ReplacingMergeTree
    PARTITION BY toYYYYMMDD(toDateTime(event_time))
    PRIMARY KEY (event_time)
    ORDER BY event_time
    SETTINGS index_granularity = 8192
    COMMENT '系统资源使用信息表';
