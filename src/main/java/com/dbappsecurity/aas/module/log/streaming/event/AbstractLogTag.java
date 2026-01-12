package com.dbappsecurity.aas.module.log.streaming.event;

/**
 * 所有日志共有的标签
 *
 * @author spike.wang
 * @ClassName AbstractLogTag.java
 * @createTime 2022/6/1 9:19:00
 */
public abstract class AbstractLogTag {

  /**
   * 日志类型
   *
   * alarm
   */
  public static final String LOG_TYPE = "logType";


  /**
   * 发生时间（微秒）
   */
  public static final String EVENT_TIME = "eventTime";

  /**
   * 传输层协议
   *
   * TCP
   */
  public static final String PROTO_TRANS = "protoTrans";

  /**
   * 应用层协议
   *
   * http
   */
  public static final String PROTO_APP = "protoApp";

  /**
   * 抓包网口
   *
   * eth0
   */
  public static final String ETHX = "ethx";

  /**
   * 会话ID
   *
   * 1935680672622128
   */
  public static final String SESSION_ID = "sessionId";

  /**
   * vlan ID
   *
   * 0
   */
  public static final String VLAN_ID = "vlanId";

  /**
   * 来源MAC
   *
   * 00-0C-29-D9-A4-2C
   */
  public static final String SMAC = "smac";

  /**
   * 来源IP
   *
   * 192.168.1.2
   */
  public static final String SIP = "sip";

  /**
   * NAT后来源地址 当前版本空
   */
  public static final String SRC_TRANS_IP = "srcTransIp";

  /**
   * 来源端口
   *
   * 49910
   */
  public static final String SPORT = "sport";

  /**
   * HTTP方法 GET/POST
   */
  public static final String HTTP_METHOD = "httpMethod";

  /**
   * 请求域名 www.baidu.com。取host请求头。如果没有host请求头，就拼接dip:dport
   */
  public static final String REQ_DOMAIN = "reqDomain";


  /**
   * 请求URL /anything/VE1ehRtQhHo?user=aaa
   */
  public static final String REQ_URL = "reqUrl";

  /**
   * 请求User-Agent Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)
   */
  public static final String USER_AGENT = "userAgent";

  /**
   * 代理之前的源IP 当前版本空
   */
  public static final String XFF = "xff";

  /**
   * 登录用户
   */
  public static final String LOGIN_USER = "loginUser";

  /**
   * API路径分片 Map(String, String) map字符串 /api/user/1234 - {‘0’:‘api’,‘1’: ‘user’,‘2’: ‘1234’}
   */
  public static final String API_PATH_SEGMENTS = "apiPathSegments";

  /**
   * API类型 upload、download
   */
  public static final String API_TYPE = "apiType";

  /**
   * 请求信息长度（字节）
   *
   * 235
   */
  public static final String REQ_LEN = "reqLen";

  /**
   * 请求行
   *
   * 235
   */
  public static final String REQ_LINE = "reqLine";

  /**
   * 请求头全部内容，Map(LowCardinality(String), String) map字符串 {‘Host’: ‘192.168.36.163:8000’, ‘User-Agent’:  ‘Mozilla/4.0
   * (compatible; MSIE 6.0; Windows NT 5.1; SV1)’}
   */
  public static final String REQ_HEADER_ALL = "reqHeaderAll";

  /**
   * 请求体
   */
  public static final String REQ_BODY = "reqBody";

  /**
   * 目的MAC
   *
   * 00-50-56-E2-5F-19
   */
  public static final String DMAC = "dmac";

  /**
   * 目的IP
   *
   * 192.168.1.1
   */
  public static final String DIP = "dip";

  /**
   * 目的端口
   *
   * 5000
   */
  public static final String DPORT = "dport";

  /**
   * 响应信息长度（字节）
   *
   * 586
   */
  public static final String RSP_LEN = "rspLen";

  /**
   * 响应行
   *
   * 586
   */
  public static final String RSP_LINE = "rspLine";

  /**
   * 响应头全部内容，Map(LowCardinality(String), String) map字符串 {'Connection':  'keep-alive', 'Content-Length':  '2890',
   * 'Content-Type':  'application/json; charset=utf-8'}
   */
  public static final String RSP_HEADER_ALL = "rspHeaderAll";

  /**
   * 响应体
   */
  public static final String RSP_BODY = "rspBody";

  /**
   * 响应码
   */
  public static final String RSP_CODE = "rspCode";

  /**
   * 响应时间（微秒）
   *
   * 1000
   */
  public static final String RSP_TIME = "rspTime";

  /**
   * 响应内容是否成功 默认1，成功1，失败0
   */
  public static final String RSP_SUCCESS = "rspSuccess";

  /**
   * 响应头Content-Type 从响应头提取而来，去掉编码信息 application/json
   */
  public static final String CONTENT_TYPE = "contentType";

  /**
   * 数据标签及等级 Map(LowCardinality(String), Int64) map 字符串 {‘身份证’: 1, ‘手机号’: 1}
   */
  public static final String DATA_TAG_LEVEL = "dataTagLevel";

  /**
   * 数据等级（多个值取最大）当前版本填0
   */
  public static final String DATA_LEVEL = "dataLevel";

  /**
   * 租户ID
   */
  public static final String TENANT_ID = "tenantId";

  /**
   * 访问IP所属地域名称
   */
  public static final String SIP_REGION_NAME = "sipRegionName";

  /**
   * 访问IP是否为境外 0 表示非境外 1 表示境外
   */
  public static final String IS_SIP_ABROAD = "isSipAbroad";

  /**
   * 目的IP所属地域名称
   */
  public static final String DIP_REGION_NAME = "dipRegionName";

  /**
   * 目的IP是否为境外 0 表示非境外 1 表示境外
   */
  public static final String IS_DIP_ABROAD = "isDipAbroad";

  /**
   * 是否出境 （sip和dip有且仅有一个不在境内） 0表示未出境 1表示出境
   */
  public static final String IS_DEPART_FRONTIER = "isDepartFrontier";

  /**
   * 是否出域 （sip和dip有且仅有一个不在安全域内） 0表示未出域 1表示出域
   */
  public static final String IS_DEPART_SECURITY_DOMAIN = "isDepartSecurityDomain";

  /**
   * 扩展1
   */
  public static final String EXT_1 = "ext1";

  /**
   * 扩展2
   */
  public static final String EXT_2 = "ext2";

  /**
   * 扩展3
   */
  public static final String EXT_3 = "ext3";

  /**
   * 扩展4
   */
  public static final String EXT_4 = "ext4";

  /**
   * 扩展5
   */
  public static final String EXT_5 = "ext5";

  /**
   * 扩展6
   */
  public static final String EXT_6 = "ext6";

  /**
   * 扩展7
   */
  public static final String EXT_7 = "ext7";

  /**
   * 日志发生时间（yyyy-MM-dd HH:mm:ss）
   *
   * 2022-07-15 01:46:11
   */
  public static final String EVENT_TIME_FMT = "eventTimeFmt";

  /**
   * 数据标签列表
   */
  public static final String DATA_TAG_LIST = "dataTagList";

  /**
   * 请求数据标签
   */
  public static final String REQ_DATA_TAG_NAME_ALL= "reqDataTagNameAll";

  /**
   * 返回数据标签
   */
  public static final String RSP_DATA_TAG_NAME_ALL = "rspDataTagNameAll";

  /**
   * 接口名称
   */
  public static final String FULL_REQ_PATH = "fullReqPath";

  /**
   * 接口返回数据条数
   */
  public static final String DATA_TAG_HITS_MD5_MAX_COUNT = "dataTagHitsMd5MaxCount";

  /**
   * 应用资源主键ID
   */
  public static final String APP_ID = "appId";

  /**
   * API资源主键ID
   */
  public static final String API_ID = "apiId";
}
