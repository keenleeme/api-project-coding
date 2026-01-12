CREATE TABLE IF NOT EXISTS t_res_account
(
    `account_id`                Int64,
    `account_value`             String,
    `account_comment`           Nullable(String),
    `account_life_cycle`        Nullable(String),
    `app_id`                    Nullable(Int64),
    `req_data_tag_name`         String,
    `rsp_data_tag_name`         String,
    `discover_time`             DateTime64(6),
    `last_active_time`          Nullable(DateTime64(6)),
    `last_relive_time`          Nullable(DateTime64(6)),
    `is_depart_frontier`        Int16,
    `is_depart_security_domain` Int16,
    `is_valid_login_user`       Int16
    ) ENGINE ReplacingMergeTree
ORDER BY (account_id);