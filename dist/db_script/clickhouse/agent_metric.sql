
-- Agent性能数据
CREATE TABLE IF NOT EXISTS agent_metric
(
    agent_metric_time       UInt64 COMMENT 'agent指标采集时间' CODEC(DoubleDelta),
    agent_id LowCardinality(String) COMMENT 'agent的ID',
    agent_ip LowCardinality(String) COMMENT 'agent的IP',
    agent_info_exists       UInt16 COMMENT 'agent的控制链路是否存在',
    agent_data_exists       UInt16 COMMENT 'agent的数据链路是否存在',
    agent_cpu_usage         Float32 COMMENT 'agent的CPU使用率' CODEC(Gorilla),
    agent_mem_usage         Float32 COMMENT 'agent的内存使用率' CODEC(Gorilla),
    agent_system_type       UInt32 COMMENT 'agent的操作系统类型',
    agent_version LowCardinality(String) COMMENT 'agent版本号',
    agent_drop_packets      UInt64 COMMENT 'agent丢包数量',
    agent_sys_cpu_usage     Float32 COMMENT '操作系统CPU使用率' CODEC(Gorilla),
    agent_sys_mem_usage     Float32 COMMENT '操作系统内存使用率' CODEC(Gorilla),
    agent_read_io           UInt64 COMMENT 'agent的磁盘读取IO',
    agent_write_io          UInt64 COMMENT 'agent的磁盘写入IO',
    agent_sys_read_io       UInt64 COMMENT '操作系统的磁盘读取IO',
    agent_sys_write_io      UInt64 COMMENT '操作系统的磁盘写入IO',
    agent_connection_time   UInt64 COMMENT 'agent连接建立时间',
    agent_flow              Float32 COMMENT 'agent转发流量速率' CODEC(Gorilla),
    agent_last_receive_time UInt64 COMMENT 'agent最后一次收包时间'
    ) ENGINE = ReplacingMergeTree
    PARTITION BY toYYYYMMDD(toDateTime(agent_metric_time / 1000))
    PRIMARY KEY (agent_id, agent_metric_time)
    ORDER BY (agent_id, agent_metric_time)
    TTL toDateTime(agent_metric_time / 1000) + INTERVAL 1 YEAR -- 数据保存1年
    SETTINGS index_granularity = 8192
    COMMENT 'Agent性能数据'
;
