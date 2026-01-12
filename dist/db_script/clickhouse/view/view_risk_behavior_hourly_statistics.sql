-- 创建行为风险小时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_risk_behavior_hourly_statistics
REFRESH EVERY 1 HOUR OFFSET 10 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
APPEND
TO t_risk_behavior_hourly_statistics
AS(
WITH risk_behavior_agg AS (
        SELECT
       t1.risk_id AS risk_id,
        MAX(t1.alarm_id) AS alarm_id,
        COUNT() AS risk_behavior_hit_num,
        MAX(t1.event_time_fmt) AS last_active_time,
        argMax(t1.alarm_level,t1.alarm_id) AS policy_behavior_level,
        argMax(t1.alarm_name,t1.alarm_id) AS policy_behavior_name,
        argMax(t1.sip_region_name,t1.alarm_id) AS sip_region_name,
        SUM(t1.data_tag_num) AS data_tag_num,
        arrayDistinct(array_concat_agg(t1.req_data_tag_name_all)) AS req_data_tag_name_all,
        arrayDistinct(array_concat_agg(t1.rsp_data_tag_name_all)) AS rsp_data_tag_name_all,
        toStartOfHour(t1.create_time) AS statistic_hour
FROM log_alarm t1
WHERE length(t1.audit_id_all) = 1 AND policy_class = 'behavior'
AND t1.create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND t1.create_time < toStartOfHour(now())
GROUP BY t1.risk_id, statistic_hour

UNION ALL

SELECT
    -- log_alarm需要新增字段risk_id用于表示脆弱性风险主键Id
    t1.risk_id AS risk_id,
        MAX(t1.alarm_id) AS alarm_id,
        COUNT() AS risk_behavior_hit_num,
        MAX(t1.event_time_fmt) AS last_active_time,
        argMax(t1.alarm_level,t1.alarm_id) AS policy_behavior_level,
        argMax(t1.alarm_name,t1.alarm_id) AS policy_behavior_name,
        argMax(t1.sip_region_name,t1.alarm_id) AS sip_region_name,
        --使用arrayMap将原始audit_id集合转换为数据标签数量集合，再使用arraySum累加数据标签数量
        arraySum(arrayMap(x->dictGet(dict_risk_behavior_data_tag,'data_tag_num',x),arrayDistinct(array_concat_agg(t1.audit_id_all)))) AS data_tag_num,
        arrayDistinct(arrayFlatten(arrayMap(x->dictGet(dict_risk_behavior_data_tag,'req_data_tag_name_all',x),arrayDistinct(array_concat_agg(t1.audit_id_all))))) AS req_data_tag_name_all,
        arrayDistinct(arrayFlatten(arrayMap(x->dictGet(dict_risk_behavior_data_tag,'rsp_data_tag_name_all',x),arrayDistinct(array_concat_agg(t1.audit_id_all))))) AS rsp_data_tag_name_all,
        toStartOfHour(t1.create_time) AS statistic_hour
            FROM log_alarm t1
WHERE length(t1.audit_id_all) > 1 AND  policy_class = 'behavior'
AND create_time >= toStartOfHour(now() - INTERVAL 1 HOUR) AND create_time < toStartOfHour(now())
GROUP BY t1.risk_id, statistic_hour
     )
SELECT
    t1.risk_id AS risk_behavior_id,
    MAX(t1.alarm_id) AS alarm_id,
    SUM(t1.risk_behavior_hit_num) AS risk_behavior_hit_num,
    MAX(t1.last_active_time) AS last_active_time,
    argMax(t1.policy_behavior_level,t1.alarm_id) AS policy_behavior_level,
    argMax(t1.policy_behavior_name,t1.alarm_id) AS policy_behavior_name,
    argMax(t1.sip_region_name,t1.alarm_id) AS sip_region_name,
    SUM(t1.data_tag_num) AS risk_behavior_data_tag_num,
    arrayDistinct(array_concat_agg(t1.req_data_tag_name_all)) AS risk_behavior_req_data_tag_name,
    arrayDistinct(array_concat_agg(t1.rsp_data_tag_name_all)) AS risk_behavior_rsp_data_tag_name,
    t1.statistic_hour AS statistic_hour,
    now() AS create_time
FROM risk_behavior_agg t1
GROUP BY t1.risk_id, t1.statistic_hour
);