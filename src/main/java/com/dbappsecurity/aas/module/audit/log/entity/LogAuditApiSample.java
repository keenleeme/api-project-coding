package com.dbappsecurity.aas.module.audit.log.entity;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.audit.log.entity.json.StringNonNullableTypeHandler;
import com.dbappsecurity.aas.module.audit.log.entity.json.StringToMapTypeHandler;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API审计日志样例
 *
 * @author system
 * @createTime 2024/12/19 10:00:00
 */
@Data
@DS("clickhouse")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "log_audit_api_sample")
public class LogAuditApiSample extends Model<LogAuditApiSample> {

  @Serial
  private static final long serialVersionUID = 8399566776168914137L;

  /**
   * 日志主键ID
   */
  @TableField(value = "audit_id")
  private Long auditId;

  /**
   * 发生时间（Unix时间戳毫秒）
   */
  @TableField("event_time")
  private Long eventTime;

  /**
   * 应用ID
   */
  @TableField(value = "app_id")
  private String appId;

  /**
   * API ID
   */
  @TableField(value = "api_id")
  private String apiId;

  /**
   * 传输层协议
   */
  @TableField("proto_trans")
  private String protoTrans;

  /**
   * 应用层协议
   */
  @TableField("proto_app")
  private String protoApp;

  /**
   * 抓包网卡
   */
  @TableField("ethx")
  private String ethx;

  /**
   * 会话ID
   */
  @TableField("session_id")
  private String sessionId;

  /**
   * 流量VLAN的ID
   */
  @TableField("vlan_id")
  private String vlanId;

  /**
   * 来源MAC
   */
  @TableField("smac")
  private String smac;

  /**
   * 目的MAC
   */
  @TableField("dmac")
  private String dmac;

  /**
   * 来源IP(访问者IP)
   */
  @TableField("sip")
  private String sip;

  /**
   * 客户端安全域名
   */
  @TableField(value = "src_ip_domain", typeHandler = StringNonNullableTypeHandler.class)
  private String srcIpDomain;

  /**
   * NAT后来源地址 当前版本为空
   */
  @TableField(value = "src_trans_ip", typeHandler = StringNonNullableTypeHandler.class)
  private String srcTransIp;

  /**
   * 应用IP
   */
  @TableField(value = "dip")
  private String dip;

  /**
   * 服务端安全域名
   */
  @TableField(value = "dest_ip_domain", typeHandler = StringNonNullableTypeHandler.class)
  private String destIpDomain;

  /**
   * 来源端口
   */
  @TableField("sport")
  private Integer sport;

  /**
   * 应用端口
   */
  @TableField("dport")
  private Integer dport;

  /**
   * HTTP方法，HTTP、HTTPS请求方式
   */
  @TableField("http_method")
  private String httpMethod;

  /**
   * 请求域名
   */
  @TableField("req_domain")
  private String reqDomain;

  /**
   * HTTP、HTTPS请求URL
   */
  @TableField("req_url")
  private String reqUrl;

  /**
   * 请求User-Agent
   */
  @TableField(value = "user_agent", typeHandler = StringNonNullableTypeHandler.class)
  private String userAgent;

  /**
   * 响应头Content-Type
   */
  @TableField("content_type")
  private String contentType;

  /**
   * 代理之前的源IP 当前版本为空
   */
  @TableField("xff")
  private String xff;

  /**
   * 登录账号
   */
  @TableField(value = "login_user", typeHandler = StringNonNullableTypeHandler.class)
  private String loginUser;

  /**
   * API路径分片 Map(String, String) map字符串
   * <br>
   * 例如：
   * <ul>
   *   <li>/api/user/1234 - {'0':'api','1': 'user','2': '1234'}</li>
   *   <li>/api/user///1234 - {'0': 'api','1': 'user','2': '','3': '','4': '1234'}</li>
   *   <li>/api/user//../1234 - {'0': 'api','1': 'user','2': '','3': '..','4': '1234'}</li>
   *   <li>/ - {}</li>
   * </ul>
   */
  @TableField(value = "api_path_segments", typeHandler = StringToMapTypeHandler.class)
  private Map<String, String> apiPathSegments;

  /**
   * API 类型
   */
  @TableField(value = "api_type", typeHandler = StringNonNullableTypeHandler.class)
  private String apiType;

  /**
   * 请求报文长度（单位字节）
   */
  @TableField("req_len")
  private Long reqLen;

  /**
   * 响应报文长度（单位字节）
   */
  @TableField("rsp_len")
  private Long rspLen;

  /**
   * 请求行
   */
  @TableField("req_line")
  private String reqLine;

  /**
   * 响应行
   */
  @TableField("rsp_line")
  private String rspLine;

  /**
   * 请求头全部内容，Map(LowCardinality(String), String)
   * {'Host': '192.168.36.163:8000', 'User-Agent':  'Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)'}
   */
  @TableField(value = "req_header_all", typeHandler = StringToMapTypeHandler.class)
  private Map<String, String> reqHeaderAll;

  /**
   * 响应头全部内容，Map(LowCardinality(String), String) map字符串
   * {'Connection':  'keep-alive', 'Content-Length':  '2890', 'Content-Type':  'application/json; charset=utf-8'}
   */
  @TableField(value = "rsp_header_all", typeHandler = StringToMapTypeHandler.class)
  private Map<String, String> rspHeaderAll;

  /**
   * 请求体
   */
  @TableField("req_body")
  private String reqBody;

  /**
   * 响应体
   */
  @TableField("rsp_body")
  private String rspBody;

  /**
   * 响应码
   */
  @TableField("rsp_code")
  private String rspCode;

  /**
   * 响应耗时（单位微秒）
   */
  @TableField("rsp_time")
  private Long rspTime;

  /**
   * 是否告警 0-不告警 1-告警
   */
  @TableField("is_alarm")
  private Integer isAlarm;

  /**
   * 响应内容是否成功 默认1，成功1，失败0
   */
  @TableField("rsp_success")
  private Integer rspSuccess;

  /**
   * 数据标签及等级 Map(LowCardinality(String), Int64) map 字符串
   * {'身份证': 1, '手机号': 1}
   */
  @TableField("data_tag_level")
  private Map<String, Integer> dataTagLevel;

  /**
   * 数据等级（多个值取最大）当前版本填0
   */
  @TableField("data_level")
  private Long dataLevel;

  /**
   * 数据标签名称命中详情
   */
  @TableField(value = "data_tag_hit_details", typeHandler = StringToMapTypeHandler.class)
  private Map<String, List<String>> dataTagHitDetails;

  /**
   * 数据标签名称同主键ID映射
   */
  @TableField(value = "data_tag_name_id_relation", typeHandler = StringToMapTypeHandler.class)
  private Map<String, String> dataTagNameIdRelation;

  /**
   * 数据标签值数量总和
   */
  @TableField("data_tag_num")
  private Long dataTagNum;

  /**
   * 请求数据标签
   */
  @TableField(value = "req_data_tag_name_all")
  private List<String> reqDataTagNameAll;

  /**
   * 返回数据标签
   */
  @TableField(value = "rsp_data_tag_name_all")
  private List<String> rspDataTagNameAll;

  /**
   * API样例展示
   */
  @TableField(value = "api_sample_display", typeHandler = StringNonNullableTypeHandler.class)
  private String apiSampleDisplay;

  /**
   * 文件名称 Array(String) 字符串数组
   * ["文件1.jpg", "文件2.png", "文件3.jpg"]
   */
  @TableField("file_name_all")
  private String fileNameAll;

  /**
   * 文件md5 Array(String) 字符串数组
   * ["5e4edc3d65","5e4edc3d66","5e4edc3d67"]
   */
  @TableField("file_md5_all")
  private String fileMd5All;

  /**
   * 文件ID Array(UInt64) 整型数组
   * [1285211503,1285211504,1285211505]
   */
  @TableField("file_id_all")
  private String fileIdAll;

  /**
   * 源IP地域名称
   */
  @TableField("sip_region_name")
  private String sipRegionName;

  /**
   * 文件上传数量
   */
  @TableField("file_upload_num")
  private Long fileUploadNum;

  /**
   * 文件下载数量
   */
  @TableField("file_download_num")
  private Long fileDownloadNum;

  /**
   * 是否是API审计 0 否 1 是
   */
  @TableField("is_api_audit")
  private Integer isApiAudit;

  /**
   * 租户ID
   */
  @TableField("tenant_id")
  private String tenantId;

  @TableField("ext1")
  private String ext1;

  @TableField("ext2")
  private String ext2;

  @TableField("ext3")
  private String ext3;

  @TableField("ext4")
  private String ext4;

  @TableField("ext5")
  private String ext5;

  @TableField("ext6")
  private String ext6;

  /**
   * Map(String, String) map字符串
   */
  @TableField("ext7")
  private String ext7;

  /**
   * 目的IP端口，视图字段
   */
  @TableField(value = "dip_port", exist = false)
  private String dipPort;

  /**
   * 事件时间，视图字段
   */
  @TableField(value = "event_time_fmt", exist = false)
  private LocalDateTime eventTimeFmt;

  /**
   * 源IP转换，视图字段
   */
  @TableField(value = "sip_decimal", exist = false)
  private Long sipDecimal;

  /**
   * 大模型类型
   */
  @TableField("llm_type")
  private String llmType;

  /**
   * 创建时间
   */
  @TableField("create_time")
  private LocalDateTime createTime;

  public static final String AUDIT_ID = "audit_id";
  public static final String EVENT_TIME = "event_time";
  public static final String APP_ID = "app_id";
  public static final String API_ID = "api_id";
  public static final String PROTO_TRANS = "proto_trans";
  public static final String PROTO_APP = "proto_app";
  public static final String ETHX = "ethx";
  public static final String SESSION_ID = "session_id";
  public static final String VLAN_ID = "vlan_id";
  public static final String SMAC = "smac";
  public static final String DMAC = "dmac";
  public static final String SIP = "sip";
  public static final String SRC_TRANS_IP = "src_trans_ip";
  public static final String DIP = "dip";
  public static final String SPORT = "sport";
  public static final String DPORT = "dport";
  public static final String HTTP_METHOD = "http_method";
  public static final String REQ_DOMAIN = "req_domain";
  public static final String REQ_URL = "req_url";
  public static final String USER_AGENT = "user_agent";
  public static final String XFF = "xff";
  public static final String CONTENT_TYPE = "content_type";
  public static final String LOGIN_USER = "login_user";
  public static final String API_PATH_SEGMENTS = "api_path_segments";
  public static final String API_TYPE = "api_type";
  public static final String REQ_LEN = "req_len";
  public static final String RSP_LEN = "rsp_len";
  public static final String REQ_LINE = "req_line";
  public static final String RSP_LINE = "rsp_line";
  public static final String REQ_HEADER_ALL = "req_header_all";
  public static final String RSP_HEADER_ALL = "rsp_header_all";
  public static final String REQ_BODY = "req_body";
  public static final String RSP_BODY = "rsp_body";
  public static final String RSP_CODE = "rsp_code";
  public static final String RSP_TIME = "rsp_time";
  public static final String IS_ALARM = "is_alarm";
  public static final String RSP_SUCCESS = "rsp_success";
  public static final String DATA_TAG_LEVEL = "data_tag_level";
  public static final String DATA_LEVEL = "data_level";
  public static final String TENANT_ID = "tenant_id";
  public static final String FILE_NAME_ALL = "file_name_all";
  public static final String FILE_MD5_ALL = "file_md5_all";
  public static final String FILE_ID_ALL = "file_id_all";
  public static final String DATA_TAG_HIT_DETAILS = "data_tag_hit_details";
  public static final String DATA_TAG_NAME_ID_RELATION = "data_tag_name_id_relation";
  public static final String REQ_DATA_TAG_NAME_ALL = "req_data_tag_name_all";
  public static final String RSP_DATA_TAG_NAME_ALL = "rsp_data_tag_name_all";
  public static final String FILE_UPLOAD_NUM = "file_upload_num";
  public static final String FILE_DOWNLOAD_NUM = "file_download_num";
  public static final String IS_API_AUDIT = "is_api_audit";
  public static final String EXT1 = "ext1";
  public static final String EXT2 = "ext2";
  public static final String EXT3 = "ext3";
  public static final String EXT4 = "ext4";
  public static final String EXT5 = "ext5";
  public static final String EXT6 = "ext6";
  public static final String EXT7 = "ext7";
  public static final String DIP_PORT = "dip_port";
  public static final String EVENT_TIME_FMT = "event_time_fmt";
  public static final String CREATE_TIME = "create_time";
  public static final String DATA_TAG_NUM = "data_tag_num";
  public static final String LLM_TYPE = "llm_type";

  @Override
  public Serializable pkVal() {
    return this.eventTime;
  }

}