-- 首页 APP生命周期分布可刷新物化视图
CREATE MATERIALIZED VIEW
IF NOT EXISTS report_front_page_view_res_app_life_cycle_distribution
REFRESH EVERY 1 HOUR OFFSET 15 MINUTE RANDOMIZE FOR 8 MINUTE
DEPENDS ON view_t_res_app
SETTINGS refresh_retries  = 3
TO report_front_page_res_app_life_cycle_distribution
AS (
SELECT
    CASE t1.app_life_cycle
    WHEN 'offline' THEN '疑似下线'
    WHEN 'new' THEN '新发现'
    WHEN 'relive' THEN '复活'
    WHEN 'active' THEN '活跃'
    ELSE '' END
    AS app_life_cycle_name,
    COUNT(0) AS app_count
FROM t_res_app t1
GROUP BY app_life_cycle_name
ORDER BY app_count DESC
);