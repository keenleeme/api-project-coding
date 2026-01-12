CREATE TABLE IF NOT EXISTS t_res_app_file_relate
(
       `id` Int64,                                                                                   
       `app_id` Int64,                                                                               
       `file_res_id` Int64)
ENGINE ReplacingMergeTree
ORDER BY (id);