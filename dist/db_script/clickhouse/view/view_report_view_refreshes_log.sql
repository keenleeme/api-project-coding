-- 创建可刷新物化视图记录表定时统计物化视图
CREATE MATERIALIZED VIEW IF NOT EXISTS view_report_view_refreshes_log
REFRESH EVERY 1 HOUR OFFSET 50 MINUTE
SETTINGS refresh_retries = 3
APPEND TO report_view_refreshes_log
AS (
    SELECT
        generateUUIDv4() AS report_view_refreshes_log_id,
        now() AS statistic_hour,
        database,
        view,
        uuid,
        status,
        last_success_time,
        last_success_duration_ms,
        last_refresh_time,
        last_refresh_replica,
        next_refresh_time,
        exception,
        retry,
        progress,
        read_rows,
        read_bytes,
        total_rows,
        written_rows,
        written_bytes
    FROM system.view_refreshes
);