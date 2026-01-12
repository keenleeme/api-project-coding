-- 首页 API生命周期分布可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_view_front_page_res_api_life_cycle_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_res_api
SETTINGS refresh_retries  = 3
TO report_front_page_res_api_life_cycle_distribution
AS (
SELECT
    CASE t1.api_life_cycle
    WHEN 'offline' THEN '疑似下线'
    WHEN 'new' THEN '新发现'
    WHEN 'relive' THEN '复活'
    WHEN 'active' THEN '活跃'
    ELSE '' END
    AS api_life_cycle_name,
    COUNT(0) AS api_count
FROM t_res_api t1
WHERE t1.api_class = 'api'
GROUP BY api_life_cycle_name
ORDER BY api_count DESC
);