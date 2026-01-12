package com.dbappsecurity.aas.module.audit.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 文件日志
 *
 *
 * @author stream.shen

 * @createTime 2022/04/28 09:39:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("log_file")
public class FileLog extends Model<FileLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 审计日志主键ID
   */
  @TableField(value = "audit_id")
  private String auditId;

  /**
   * 文件日志主键ID
   */
  @TableId(value = "file_id", type = IdType.AUTO)
  private String fileId;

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
   * NAT后来源地址 当前版本为空
   */
  @TableField("src_trans_ip")
  private String srcTransIp;

  /**
   * 应用IP
   */
  @TableField("dip")
  private String dip;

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
  @TableField("user_agent")
  private String userAgent;

  /**
   * 代理之前的源IP 当前版本为空
   */
  @TableField("xff")
  private String xff;

  /**
   * 响应头Content-Type
   */
  @TableField("content_type")
  private String contentType;

  /**
   * 登录账号
   */
  @TableField("login_user")
  private String loginUser;

  /**
   * API路径分片 Map(String, String) map字符串
   * <br>
   * 例如：
   * <ul>
   *   <li>/api/user/1234 - {‘0’:‘api’,‘1’: ‘user’,‘2’: ‘1234’}</li>
   *   <li>/api/user///1234 - {‘0’: ‘api’,‘1’: ‘user’,‘2’: ‘’,‘3’: ’‘,’4‘: ’1234‘}</li>
   *   <li>/api/user//../1234 - {’0‘: ’api‘,’1‘: ’user‘,’2‘: ’‘,’3‘: ’..‘,’4’: ’1234‘}</li>
   *   <li>/ - {}</li>
   * </ul>
   */
  @TableField("api_path_segments")
  private String apiPathSegments;

  /**
   * API 类型
   */
  @TableField("api_type")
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
   * 请求头全部内容，Map(LowCardinality(String), String) map字符串
   * {‘Host’: ‘192.168.36.163:8000’, ‘User-Agent’:  ‘Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)’}
   */
  @TableField("req_header_all")
  private String reqHeaderAll;

  /**
   * 响应头全部内容，Map(LowCardinality(String), String) map字符串
   * {'Connection':  'keep-alive', 'Content-Length':  '2890', 'Content-Type':  'application/json; charset=utf-8'}
   */
  @TableField("rsp_header_all")
  private String rspHeaderAll;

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
   * 文件名称
   */
  @TableField("file_name")
  private String fileName;

  /**
   * 文件类型
   */
  @TableField("file_type")
  private String fileType;

  /**
   * 文件操作类型
   */
  @TableField("file_op_type")
  private String fileOpType;

  /**
   * 文件大小
   */
  @TableField("file_size")
  private Long fileSize;

  /**
   * 文件的MD5
   */
  @TableField("file_md5")
  private String fileMd5;

  /**
   * 文件的SHA256
   */
  @TableField("file_sha256")
  private String fileSha256;

  /**
   * 数据标签及等级 Map(LowCardinality(String), Int64) map 字符串
   * {‘身份证’: 1, ‘手机号’: 1}
   */
  @TableField("data_tag_level")
  private String dataTagLevel;

  /**
   * 数据等级（多个值取最大）当前版本填0
   */
  @TableField("data_level")
  private Long dataLevel;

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
   * 物化字段：目的IP端口
   * "127.0.0.1_55017"
   */
  @TableField("dip_port")
  private String dipPort;

  /**
   * 物化字段：发生时间（微秒，格式化）
   */
  @TableField("event_time_fmt")
  private LocalDateTime eventTimeFmt;

  public static final String AUDIT_ID = "audit_id";

  public static final String FILE_ID = "file_id";

  public static final String EVENT_TIME = "event_time";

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

  public static final String FILE_NAME = "file_name";

  public static final String FILE_TYPE = "file_type";

  public static final String FILE_OP_TYPE = "file_op_type";

  public static final String FILE_SIZE = "file_size";

  public static final String FILE_MD5 = "file_md5";

  public static final String FILE_SHA256 = "file_sha256";

  public static final String DATA_TAG_LEVEL = "data_tag_level";

  public static final String DATA_LEVEL = "data_level";

  public static final String TENANT_ID = "tenant_id";

  public static final String EXT1 = "ext1";

  public static final String EXT2 = "ext2";

  public static final String EXT3 = "ext3";

  public static final String EXT4 = "ext4";

  public static final String EXT5 = "ext5";

  public static final String EXT6 = "ext6";

  public static final String EXT7 = "ext7";

  public static final String DIP_PORT = "dip_port";

  public static final String EVENT_TIME_FMT = "event_time_fmt";

  @Override
  public Serializable pkVal() {
      return this.eventTime;
  }

}
