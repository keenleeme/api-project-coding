-- postgresql引擎，连接本地postgresql数据库
CREATE DATABASE IF NOT EXISTS pg
    ENGINE = PostgreSQL('${dh}:${dp}', '${dn}', '${du}', '${dw}');
