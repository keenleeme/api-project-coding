-- 创建数据字典的PG引擎表
CREATE TABLE IF NOT EXISTS t_dict_ip
(
    `ip_dict_id`         Int64,
    `ip_dict_name`       String,
    `ip_dict_expression` String,
    `ip_dict_status`     String
)
    ENGINE = PostgreSQL('${dh}:${dp}', '${dn}', 't_dict_ip', '${du}', '${dw}');