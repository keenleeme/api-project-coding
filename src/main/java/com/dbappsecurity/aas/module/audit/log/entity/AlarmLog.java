package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 告警日志
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("log_alarm")
public class AlarmLog extends Model<AlarmLog> {

  private static final long serialVersionUID = 1L;

  /**
   * 告警日志主键ID
   */
  @OrderByField
  @TableId(value = "alarm_id", type = IdType.AUTO)
  private String alarmId;

  /**
   * 审计日志ID列表 Array(UInt64) 数组 字符串
   */
  @TableField(value = "audit_id_all")
  private String auditIdAll;

  /**
   * 发生时间（Unix时间戳毫秒）
   */
  @OrderByField
  @TableField(value = "event_time")
  private Long eventTime;

  /**
   * 应用ID
   */
  @TableField(value = "app_id")
  private String appId;

  /**
   * API资源ID
   */
  @TableField(value = "api_id")
  private String apiId;

  /**
   * 账号资源ID
   */
  @TableField(value = "account_id")
  private String accountId;

  /**
   * 传输层协议
   */
  @TableField("proto_trans")
  private String protoTrans;

  /**
   * 应用层协议
   */
  @OrderByField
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
  @OrderByField
  @TableField("sip")
  private String sip;

  /**
   * 服务端安全域名
   */
  @TableField("src_ip_domain")
  private String srcIpDomain;

  /**
   * NAT后来源地址 当前版本为空
   */
  @TableField("src_trans_ip")
  private String srcTransIp;

  /**
   * 应用IP
   */
  @OrderByField
  @TableField("dip")
  private String dip;

  /**
   * 服务端安全域名
   */
  @TableField("dest_ip_domain")
  private String destIpDomain;

  /**
   * 来源端口
   */
  @OrderByField
  @TableField("sport")
  private Integer sport;

  /**
   * 应用端口
   */
  @OrderByField
  @TableField("dport")
  private Integer dport;

  /**
   * HTTP方法，HTTP、HTTPS请求方式
   */
  @OrderByField
  @TableField("http_method")
  private String httpMethod;

  /**
   * 请求域名
   */
  @OrderByField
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
  @OrderByField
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
  @OrderByField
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
  @OrderByField
  @TableField("rsp_code")
  private String rspCode;

  /**
   * 响应耗时（单位微秒）
   */
  @OrderByField
  @TableField("rsp_time")
  private Long rspTime;

  /**
   * 响应内容是否成功 默认1，成功1，失败0
   */
  @OrderByField
  @TableField("rsp_success")
  private Integer rspSuccess;

  /**
   * 告警名称(策略名称)
   */
  @TableField("alarm_name")
  private String alarmName;

  /**
   * 告警等级(策略等级)
   */
  @OrderByField
  @TableField("alarm_level")
  private String alarmLevel;

  /**
   * 策略ID
   */
  @TableField("policy_id")
  private String policyId;

  /**
   * 风险策略类型：脆弱性风险策略fragility 行为风险策略behavior
   */
  @TableField("policy_class")
  private PolicyClassEnum policyClass;

  /**
   * 数据标签命中详情信息
   */
  @TableField("data_tag_hit_details")
  private Map<String, List<String>> dataTagHitDetails;

  /**
   * 数据标签名称同主键ID映射
   */
  @TableField("data_tag_name_id_relation")
  private Map<String,String> dataTagNameIdRelation;

  /**
   * 请求数据标签
   */
  @TableField("req_data_tag_name_all")
  private String reqDataTagNameAll;

  /**
   * 返回数据标签
   */
  @TableField("rsp_data_tag_name_all")
  private String rspDataTagNameAll;

  /**
   * 源IP所在地域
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
   * 检测到产生告警的文本内容
   */
  @TableField("match_text")
  private String matchText;

  /**
   * 数据标签及等级 Map(LowCardinality(String), Int64) map 字符串
   * {‘身份证’: 1, ‘手机号’: 1}
   */
  @TableField("data_tag_level")
  private String dataTagLevel;

  /**
   * API样例展示
   */
  @TableField("api_sample_display")
  private String apiSampleDisplay;

  /**
   * 数据等级（多个值取最大）当前版本填0
   */
  @OrderByField
  @TableField("data_level")
  private Long dataLevel;

  /**
   * 租户ID
   */
  @TableField("tenant_id")
  private String tenantId;

  /**
   * 文件名称 Array(String) 数组字符串
   * "['文件1.jpg', '文件2.png', '文件3.jpg']"
   */
  @TableField("file_name_all")
  private String fileNameAll;

  /**
   * 文件md5 Array(String) 数组字符串
   * "['5e4edc3d65','5e4edc3d66','5e4edc3d67']"
   */
  @TableField("file_md5_all")
  private String fileMd5All;

  /**
   * 文件ID Array(String) 数组字符串
   * "['1285211503','1285211504','1285211505']"
   */
  @TableField("file_id_all")
  private String fileIdAll;

  /**
   * 是否是API审计 0 否 1 是
   */
  @TableField("is_api_audit")
  private Integer isApiAudit;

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

  public static final String ALARM_ID = "alarm_id";

  public static final String AUDIT_ID_ALL = "audit_id_all";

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

  public static final String RSP_SUCCESS = "rsp_success";

  public static final String ALARM_NAME = "alarm_name";

  public static final String ALARM_LEVEL = "alarm_level";

  public static final String POLICY_ID = "policy_id";

  public static final String POLICY_CLASS = "policy_class";

  public static final String DATA_TAG_HIT_DETAILS = "data_tag_hit_details";

  public static final String DATA_TAG_NAME_ID_RELATION = "data_tag_name_id_relation";

  public static final String FILE_UPLOAD_NUM = "file_upload_num";

  public static final String FILE_DOWNLOAD_NUM = "file_download_num";

  public static final String MATCH_TEXT = "match_text";

  public static final String DATA_TAG_LEVEL = "data_tag_level";

  public static final String DATA_LEVEL = "data_level";

  public static final String TENANT_ID = "tenant_id";

  public static final String FILE_NAME_ALL = "file_name_all";

  public static final String FILE_MD5_ALL = "file_md5_all";

  public static final String FILE_ID_ALL = "file_id_all";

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

  @Override
  public Serializable pkVal() {
    return this.eventTime;
  }

  /**
   * 告警等级枚举
   */
  @Getter
  @AllArgsConstructor
  public enum AlarmLevelEnum {
    /**
     * 信息
     */
    INFO(0, "信息"),
    /**
     * 低危
     */
    LOW(1, "低危"),
    /**
     * 中危
     */
    MIDDLE(2, "中危"),
    /**
     * 高危
     */
    HIGH(3, "高危");

    @EnumValue
    @JsonValue
    private final Integer value;

    private final String desc;

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static String getDesc(Integer value) {
      if (ObjectUtil.isNull(value)) {
        return "--";
      }
      switch (value) {
        case 0:
          return AlarmLevelEnum.INFO.getDesc();
        case 1:
          return AlarmLevelEnum.LOW.getDesc();
        case 2:
          return AlarmLevelEnum.MIDDLE.getDesc();
        case 3:
          return AlarmLevelEnum.HIGH.getDesc();
        default:
          return "--";
      }
    }
  }

}
