
-- API审计日志数据聚合表
CREATE TABLE IF NOT EXISTS default.log_audit_agg
(
    `audit_id` UInt64,
    `event_time` UInt64,
    `api_id` UInt64,
    `app_id` Int64,
    `proto_app` LowCardinality(String),
    `sip` String,
    `sport` UInt16,
    `src_trans_ip` String,
    `dip` String,
    `dport` UInt16,
    `http_method` LowCardinality(String),
    `req_domain` LowCardinality(String),
    `req_url` String,
    `api_path` String,
    `login_user` String,
    `api_type` LowCardinality(String),
    `api_type_id` String,
    `rsp_code` String,
    `dip_port` LowCardinality(String),
    INDEX idx_audit_id audit_id TYPE minmax GRANULARITY 8,
    INDEX idx_api_id api_id TYPE minmax GRANULARITY 8,
    INDEX idx_app_id app_id TYPE minmax GRANULARITY 8,
    INDEX idx_sip sip TYPE set(0) GRANULARITY 4,
    INDEX idx_sport sport TYPE set(0) GRANULARITY 4,
    INDEX idx_dip dip TYPE set(0) GRANULARITY 4,
    INDEX idx_dport dport TYPE set(0) GRANULARITY 4,
    INDEX idx_http_method http_method TYPE set(0) GRANULARITY 4,
    INDEX idx_req_domain req_domain TYPE tokenbf_v1(512, 2, 0) GRANULARITY 1,
    INDEX idx_req_url req_url TYPE tokenbf_v1(512, 2, 0) GRANULARITY 1,
    INDEX idx_api_path api_path TYPE tokenbf_v1(512, 2, 0) GRANULARITY 1,
    INDEX idx_login_user_set login_user TYPE set(0) GRANULARITY 8,
    INDEX idx_rsp_code rsp_code TYPE set(0) GRANULARITY 8,
    PROJECTION proj_user_api
(
    SELECT
    login_user,
    api_id,
    count()
    GROUP BY
    login_user,
    api_id
    )
    )
    ENGINE = ReplacingMergeTree
    PARTITION BY toYYYYMMDD(toDateTime(event_time / 1000000))
    PRIMARY KEY (event_time, audit_id)
    ORDER BY (event_time, audit_id)
    SETTINGS index_granularity = 8192,
    deduplicate_merge_projection_mode = 'rebuild',
    enable_block_number_column = 1,
    enable_block_offset_column = 1;
