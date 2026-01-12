-- 首页 API生命周期分布预统计表
CREATE TABLE IF NOT EXISTS report_front_page_res_api_life_cycle_distribution(
`api_life_cycle_name` String,
`api_count` UInt64
) ENGINE ReplacingMergeTree
    ORDER BY (api_life_cycle_name);