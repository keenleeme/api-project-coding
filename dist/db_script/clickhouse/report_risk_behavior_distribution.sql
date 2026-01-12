CREATE TABLE IF NOT EXISTS report_risk_behavior_distribution
(
    risk_behavior_id                      UInt64,
    policy_behavior_id                    Int64,
    policy_behavior_name                  String,
    policy_behavior_level                 Int16,
    risk_behavior_curr_handle_status      String,
    app_id                                Int64,
    app_name_view                         String,
    app_status                            String,
    dip_port                              String,
    api_id                                UInt64,
    api_path                              String,
    policy_behavior_risk_type             String,
    risk_behavior_body_class              String,
    risk_behavior_body_info               String,
    risk_behavior_body_ip                 String,
    risk_behavior_body_account_name       String,
    ai_interpretation_analysis_conclusion Int16,
    risk_behavior_req_data_tag_name_arr Array (String),
    risk_behavior_rsp_data_tag_name_arr Array (String),
    discover_time                         UInt64,
    discover_time_fmt                     DateTime64(6) MATERIALIZED toDateTime64(toString(`discover_time`),0),
    last_active_time                      UInt64,
    last_active_time_fmt                  DateTime64(6) MATERIALIZED toDateTime64(toString(`last_active_time`),0),
    INDEX                                 idx_risk_behavior_id risk_behavior_id TYPE minmax GRANULARITY 8,
    INDEX                                 idx_app_id app_id TYPE minmax GRANULARITY 8
) ENGINE ReplacingMergeTree
ORDER BY (risk_behavior_id, policy_behavior_id, app_id, api_id);