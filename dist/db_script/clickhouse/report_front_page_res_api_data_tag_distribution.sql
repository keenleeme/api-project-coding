-- 首页 API数据标签分布预统计表
CREATE TABLE IF NOT EXISTS report_front_page_res_api_data_tag_distribution(
      `data_tag_name` String,
      `data_tag_id` UInt64,
      `data_tag_type` String,
      `api_num` UInt64
) ENGINE ReplacingMergeTree
    ORDER BY (data_tag_id,data_tag_name,data_tag_type);