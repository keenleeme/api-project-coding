-- 启用pgcrypto扩展
-- 适配瀚高数据没有gen_random_uuid()问题
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
