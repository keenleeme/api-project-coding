-- 创建将IPv4地址转成CIDR范围的函数
CREATE FUNCTION IF NOT EXISTS calculateIPv4CIDR AS(start_ip_str, end_ip_str) ->
  multiIf(
    start_ip_str = end_ip_str, concat(start_ip_str, '/32'),
    concat(
      IPv4NumToString(
            CAST(intDiv(
                     IPv4StringToNum(start_ip_str),
                     pow(2, floor(log2(bitXor(IPv4StringToNum(end_ip_str), IPv4StringToNum(start_ip_str)))) + 1)
            ) * pow(2, floor(log2(bitXor(IPv4StringToNum(end_ip_str), IPv4StringToNum(start_ip_str)))) + 1) AS UInt32)
        ),
        '/',
        toString(32 - (floor(log2(bitXor(IPv4StringToNum(end_ip_str), IPv4StringToNum(start_ip_str)))) + 1))
      )
  );

-- 创建将IPv6地址转成CIDR范围的函数
CREATE FUNCTION IF NOT EXISTS calculateIPv6CIDR AS(start_ipv6, end_ipv6) ->
  multiIf(
    IPv6StringToNum(start_ipv6) = IPv6StringToNum(end_ipv6),
    concat(IPv6NumToString(IPv6StringToNum(start_ipv6)), '/128'),
    multiIf(
      reinterpretAsUInt128(IPv6StringToNum(end_ipv6)) - reinterpretAsUInt128(IPv6StringToNum(start_ipv6)) <= 0,
        concat(IPv6NumToString(IPv6StringToNum(start_ipv6)), '/128'),
        concat(IPv6NumToString(IPv6StringToNum(start_ipv6)), '/',
          toString(greatest(1, least(128, 128 - floor(log2(reinterpretAsUInt128(IPv6StringToNum(end_ipv6)) - reinterpretAsUInt128(IPv6StringToNum(start_ipv6)) + 1))))))
    )
  );

-- 创建兼容IPv4和IPv6的CIDR范围计算函数
CREATE FUNCTION IF NOT EXISTS safeCalculateCIDR AS(start_ip_str, end_ip_str) ->
  multiIf(
    -- 检查输入是否为空
    start_ip_str IS NULL OR end_ip_str IS NULL OR start_ip_str = '' OR end_ip_str = '',
    'invalid/0',

    -- IPv6 处理
    position(start_ip_str, ':') > 0 OR position(end_ip_str, ':') > 0,
    if(
      isValidUTF8(start_ip_str) AND isValidUTF8(end_ip_str) AND position(start_ip_str, ':') > 0 AND position(end_ip_str, ':') > 0,
        calculateIPv6CIDR(start_ip_str, end_ip_str),
        'invalid/0'
    ),

    -- IPv4 处理
    position(start_ip_str, '.') > 0 AND position(end_ip_str, '.') > 0,
    if(
      match(start_ip_str, '^([0-9]{1,3}\\.){3}[0-9]{1,3}$') = 1 AND match(end_ip_str, '^([0-9]{1,3}\\.){3}[0-9]{1,3}$') = 1,
        calculateIPv4CIDR(start_ip_str, end_ip_str),
        'invalid/0'
    ),

    -- 默认无效
    'invalid/0'
  );

-- 创建直接根据IP获得数据字典ID的函数
CREATE FUNCTION IF NOT EXISTS dictGetIpDictId AS (ip) ->
  multiIf(
    position(ip, '.') > 0, dictGetOrDefault('dict_ip_cidr', 'ip_dict_id', tuple(toIPv4OrZero(ip)), ''),
    position(ip, ':') > 0, dictGetOrDefault('dict_ip_cidr', 'ip_dict_id', tuple(toIPv6OrZero(ip)), ''),
    ''
  );
