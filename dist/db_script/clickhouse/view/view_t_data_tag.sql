-- 创建数据标签刷新物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_data_tag
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_data_tag
EMPTY
AS (
SELECT
    data_tag_id,
    data_tag_name,
    data_tag_comment,
    data_tag_category_id,
    data_tag_grade_id,
    data_tag_status,
    data_tag_source,
    data_tag_rule_id,
    data_tag_recognition_rule,
    data_tag_sec_value_check_rule,
    data_tag_filter_rule
FROM pg.t_data_tag
);
