-- 创建数据标签表
CREATE TABLE IF NOT EXISTS t_data_tag(
    `data_tag_id` Int64,
    `data_tag_name` Nullable(String),
    `data_tag_comment` Nullable(String),
    `data_tag_category_id` Nullable(Int64),
    `data_tag_grade_id` Nullable(Int64),
    `data_tag_status` String,
    `data_tag_source` String,
    `data_tag_rule_id` Int16,
    `data_tag_recognition_rule` String,
    `data_tag_sec_value_check_rule` String,
    `data_tag_filter_rule` String
)ENGINE ReplacingMergeTree
ORDER BY (data_tag_id);
