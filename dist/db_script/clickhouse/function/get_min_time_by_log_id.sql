
-- 函数：根据日志雪花算法ID获取日志发生时间，并取误差范围的最小值
CREATE FUNCTION IF NOT EXISTS get_min_time_by_log_id AS log_id -> fromUnixTimestamp((bitShiftRight(CAST(log_id, 'Int64'), 36) + 1648742400) - 600);
