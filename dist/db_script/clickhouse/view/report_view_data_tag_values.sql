-- API暴露数据标签分布(数据标签值去重量)预统计可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_data_tag_values
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO report_data_tag_values
AS (
    SELECT
    t3.api_id,
    t3.app_id,
    t3.is_api_audit,
    t3.key AS data_tag_key,
    sum(t3.key_count) AS data_tag_key_count,
    array_concat_agg(value) AS data_tag_values,
    t3.login_user,
    t3.event_time AS event_time,
    t3.create_time AS create_time
    FROM (
        SELECT
        t2.api_id,
        t2.app_id,
        t2.is_api_audit,
        t2.login_user,
        key,
        count(key) AS key_count,
        array_concat_agg(value) AS value,
        t2.event_time,
        t2.create_time
        FROM (
            SELECT
            t1.api_id,
            t1.app_id,
            t1.is_api_audit,
            t1.login_user,
            mapKeys(t1.data_tag_hit_details) AS keys,
            mapValues(t1.data_tag_hit_details) AS values,
            toUnixTimestamp(formatDateTime(fromUnixTimestamp64Micro(t1.event_time), '%Y-%m-%d %H:00:00')) AS event_time,
            formatDateTime(t1.create_time, '%Y-%m-%d %H:00:00') AS create_time
            FROM log_audit t1
            WHERE notEmpty(t1.data_tag_hit_details)
            -- 只统计过去1小时数据 同APPEND参数配合使用
            AND create_time >= formatDateTime(now() - INTERVAL 1 HOUR, '%Y-%m-%d %H:00:00')
            AND create_time < formatDateTime(now(), '%Y-%m-%d %H:00:00')
            ) t2 ARRAY JOIN keys AS key, values AS value GROUP BY key,t2.api_id,t2.app_id,t2.is_api_audit,t2.login_user,t2.event_time,t2.create_time
        ) AS t3
    GROUP BY t3.key,t3.api_id,t3.app_id,t3.is_api_audit,t3.login_user,t3.event_time,t3.create_time
);