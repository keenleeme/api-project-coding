-- 首页 API数据标签分布预统计可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_res_api_data_tag_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_res_api,view_t_data_tag
SETTINGS refresh_retries  = 3
TO report_front_page_res_api_data_tag_distribution
AS
WITH t_res_api_req_data_tag AS (
        SELECT
        t1.api_id AS api_id,
        t3.data_tag_id AS data_tag_id,
        tag AS data_tag_name
    FROM t_res_api t1
    ARRAY JOIN t1.req_data_tag_name AS tag
    LEFT JOIN t_data_tag t3 ON t3.data_tag_name = tag
    WHERE length(t1.req_data_tag_name) >= 1
        AND t1.api_class = 'api'
        AND tag IN ('手机号码', '身份证', '银行卡', '邮箱地址', '姓名', '详细地址')
),
t_res_api_rsp_data_tag AS (
        SELECT
        t1.api_id AS api_id,
        t3.data_tag_id AS data_tag_id,
        tag AS data_tag_name
    FROM t_res_api t1
    ARRAY JOIN t1.req_data_tag_name AS tag
    LEFT JOIN t_data_tag t3 ON t3.data_tag_name = tag
    WHERE length(t1.rsp_data_tag_name) >= 1
        AND t1.api_class = 'api'
        AND tag IN ('手机号码', '身份证', '银行卡', '邮箱地址', '姓名', '详细地址')
)
SELECT
    t2.data_tag_name,
    t2.data_tag_id,
    count(DISTINCT t2.api_id) AS api_num,
    'req' AS data_tag_type
FROM t_res_api_req_data_tag t2
GROUP BY t2.data_tag_name,t2.data_tag_id

UNION ALL

SELECT
    '交集' AS data_tag_name,
    -1 AS data_tag_id,
    COUNT(0) AS api_num,
    'req' AS data_tag_type
FROM (
         SELECT t2.api_id
         FROM t_res_api_req_data_tag t2
         GROUP BY t2.api_id
         HAVING count(DISTINCT data_tag_name) = length((splitByChar(',','手机号码,身份证,银行卡,邮箱地址,姓名,详细地址')))
     ) t3
UNION ALL

SELECT
    t2.data_tag_name,
    t2.data_tag_id,
    count(DISTINCT t2.api_id) AS api_num,
    'rsp' AS data_tag_type
FROM t_res_api_rsp_data_tag t2
GROUP BY t2.data_tag_name,t2.data_tag_id

UNION ALL

SELECT
    '交集' AS data_tag_name,
    -1 AS data_tag_id,
    COUNT(0) AS api_num,
    'rsp' AS data_tag_type
FROM (
         SELECT
             t2.api_id
         FROM t_res_api_rsp_data_tag t2
         GROUP BY t2.api_id
         HAVING count(DISTINCT t2.data_tag_name) = length((splitByChar(',','手机号码,身份证,银行卡,邮箱地址,姓名,详细地址')))
     ) t3;