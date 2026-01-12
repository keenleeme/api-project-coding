CREATE MATERIALIZED VIEW IF NOT EXISTS view_t_res_file
REFRESH EVERY 1 HOUR OFFSET 5 MINUTE RANDOMIZE FOR 8 MINUTE
SETTINGS refresh_retries  = 3
TO t_res_file
AS
(
SELECT file_res_id,
       file_name,
       file_checksum,
       file_type,
       file_size,
       file_path,
       discover_time,
       data_tag_name,
       last_active_time,
       file_upload_count,
       file_download_count,
       is_depart_frontier,
       is_depart_security_domain
FROM pg.t_res_file
    );