-- 创建数据字典，可以根据IP的CIDR范围获取IP数据字典ID
CREATE DICTIONARY IF NOT EXISTS dict_ip_cidr (
    `cidr`           String,
    `ip_dict_name` String,
    `ip_dict_id`     String
)
PRIMARY KEY cidr
       -- clickhouse连接信息一定是本地，所以这里写死127.0.0.1，且端口是native协议端口，所以只能是9000，不能是HTTP端口8123
SOURCE(CLICKHOUSE(HOST '127.0.0.1' PORT 9000 USER '${cu}' PASSWORD '${cw}' DB '${cd}'
                       QUERY 'WITH ip_expanded AS (
    SELECT
        ip_dict_id,ip_dict_name,
        trim(arrayJoin(splitByChar('','', ip_dict_expression))) AS ip_expression
    FROM t_dict_ip
    where ip_dict_status = ''enable''
),
ip_parts AS (
    SELECT
        ip_dict_id,ip_dict_name,
        ip_expression,
        splitByChar(''.'', ip_expression) AS parts,
        position(ip_expression, ''-'') > 0 AS is_range,
        position(ip_expression, ''*'') > 0 AS is_wildcard,
        position(ip_expression, ''.'') > 0 AS is_ipv4,
        position(ip_expression, '':'') > 0 AS is_ipv6
    FROM ip_expanded
),
ip_processed AS (
    SELECT
        ip_dict_id,ip_dict_name,
        ip_expression,
        CASE
            WHEN is_range THEN
                trim(splitByChar(''-'', ip_expression)[1])
            WHEN is_wildcard THEN
                CASE
                    WHEN length(parts) = 4 THEN
                        arrayStringConcat([
                            if(parts[1] = ''*'', ''0'', parts[1]),
                            if(parts[2] = ''*'', ''0'', parts[2]),
                            if(parts[3] = ''*'', ''0'', parts[3]),
                            if(parts[4] = ''*'', ''1'', parts[4])
                        ], ''.'')
                    ELSE
                        replaceRegexpAll(
                            replaceRegexpOne(ip_expression, ''\\\\*$'', ''1''),
                            ''\\\\*'', ''0''
                        )
                END
            ELSE
                ip_expression
        END AS ip_range_start,

        CASE
            WHEN is_range THEN
                trim(splitByChar(''-'', ip_expression)[2])
            WHEN is_wildcard THEN
                CASE
                    WHEN length(parts) = 4 THEN
                        arrayStringConcat([
                            if(parts[1] = ''*'', ''255'', parts[1]),
                            if(parts[2] = ''*'', ''255'', parts[2]),
                            if(parts[3] = ''*'', ''255'', parts[3]),
                            if(parts[4] = ''*'', ''254'', parts[4])
                        ], ''.'')
                    ELSE
                        replaceRegexpAll(
                            replaceRegexpOne(ip_expression, ''\\\\*$'', ''254''),
                            ''\\\\*'', ''255''
                        )
                END
            ELSE
                ip_expression
        END AS ip_range_end
    FROM ip_parts
    WHERE (is_ipv4 OR is_ipv6)
)
SELECT
    safeCalculateCIDR(ip_range_start, ip_range_end) cidr,arrayStringConcat(groupUniqArray(ip_dict_name), '','') ip_dict_name,
    arrayStringConcat(groupUniqArray(ip_dict_id), '','') ip_dict_id
FROM ip_processed
where safeCalculateCIDR(ip_range_start, ip_range_end) != ''invalid/0''
group by cidr
ORDER BY cidr'))
LIFETIME(MIN 300 MAX 360)
LAYOUT(IP_TRIE());