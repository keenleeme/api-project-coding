-- 创建行为风险关联审计日志数据标签字典
CREATE DICTIONARY dict_risk_behavior_data_tag(
    `audit_id` UInt64,
    `req_data_tag_name_all` Array(String),
    `rsp_data_tag_name_all` Array(String),
    `data_tag_num` UInt64
)
PRIMARY KEY audit_id
       -- clickhouse连接信息一定是本地，所以这里写死127.0.0.1，且端口是native协议端口，所以只能是9000，不能是HTTP端口8123
    SOURCE ( CLICKHOUSE(HOST '127.0.0.1' PORT 9000 USER '${cu}' PASSWORD '${cw}' DB '${cd}'
             QUERY 'SELECT audit_id,req_data_tag_name_all,rsp_data_tag_name_all,data_tag_num
FROM log_audit
WHERE create_time > now() - INTERVAL 24 HOUR
AND (notEmpty(req_data_tag_name_all) OR notEmpty(rsp_data_tag_name_all))'))
-- 设置MIN为 600s 表示 log_audit表有数据变动 十分钟内当前字典表都不会更新，
-- 设置MAX为 1200 表示 字段数据最大缓存时间为20分钟，20后再次查询才会重新加载字典数据
-- 降低当前字典刷新频率
LIFETIME ( MIN 600 MAX 1200 )
LAYOUT ( COMPLEX_KEY_CACHE(SIZE_IN_CELLS 1000000) );