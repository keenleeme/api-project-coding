-- 首页 APP生命周期分布预统计表
CREATE TABLE IF NOT EXISTS report_front_page_res_app_life_cycle_distribution(
    `app_life_cycle_name` String,
    `app_count` UInt64
) ENGINE ReplacingMergeTree
    ORDER BY (app_life_cycle_name);