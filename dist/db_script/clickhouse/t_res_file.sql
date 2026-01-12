CREATE TABLE IF NOT EXISTS t_res_file
(
    `file_res_id`               Int64,
    `file_name`                 String,
    `file_checksum`             Nullable(String),
    `file_type`                 Nullable(String),
    `file_size`                 Nullable(Int64),
    `file_path`                 Nullable(String),
    `discover_time`             DateTime64(6),
    `data_tag_name`             String,
    `last_active_time`          Nullable(DateTime64(6)),
    `file_upload_count`         Nullable(Int64),
    `file_download_count`       Nullable(Int64),
    `is_depart_frontier`        Int16,
    `is_depart_security_domain` Int16
    ) ENGINE ReplacingMergeTree
    ORDER BY (file_res_id);