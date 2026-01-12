package com.dbappsecurity.aas.module.log.streaming.event;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.utils.JacksonUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.net.URI;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.apache.commons.text.lookup.StringLookup;
import org.apache.commons.text.translate.AggregateTranslator;
import org.apache.commons.text.translate.EntityArrays;
import org.apache.commons.text.translate.LookupTranslator;

/**
 * 日志事件的统一抽象
 *
 * @author spike.wang
 * @ClassName AbstractLogEvent.java
 * @createTime 2022/5/16 17:17:00
 */
@Slf4j
@Data
public abstract class AbstractLogEvent implements Serializable {

  /**
   * 格式化的时间格式
   */
  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  /**
   * JSON下特殊字符转义
   */
  private static final AggregateTranslator ESCAPE_JSON = new AggregateTranslator(
      new LookupTranslator(Map.of("\"", "\\\"", "\\", "\\\\")),
      new LookupTranslator(EntityArrays.JAVA_CTRL_CHARS_ESCAPE));

  /**
   * topic类型
   */
  @JsonIgnore
  private String topicType;

  /**
   * 日志类型枚举
   */
  @JsonProperty("logType")
  private LogTypeEnum logType;


  /**
   * 审计日志ID
   */
  @JsonProperty("event_time")
  private Long eventTime;

  /**
   * 应用IP
   */
  @JsonProperty("dip")
  private String dip;

  /**
   * 服务端安全域名
   */
  @JsonProperty("dest_ip_domain")
  private String destIpDomain;

  /**
   * 目的MAC
   */
  @JsonProperty("dmac")
  private String dmac;

  /**
   * 应用端口
   */
  @JsonProperty("dport")
  private Integer dport;

  /**
   * 数据标签及等级 {‘身份证’: 1, ‘手机号’: 1} {‘身份证’: 1, ‘手机号’: 1}
   */
  @JsonProperty("data_tag_level")
  private Map<String, Integer> dataTagLevel;

  /**
   * 数据等级（多个值取最大）当前版本填0
   */
  @JsonProperty("data_level")
  private Long dataLevel;

  /**
   * 数据标签样例展示
   */
  @JsonIgnore
  private String apiSampleDisplay;

  /**
   * 数据标签样例展示（byte[]形式，用于序列化时快速写JSON，避免转义带来的性能损失。业务代码一般不使用此字段，此字段用于快速转发）
   *
   * @see RawBytesFieldDeserializer
   */
  @JsonProperty("api_sample_display")
  @JsonDeserialize(using = RawBytesFieldDeserializer.class)
  @JsonSerialize(using = RawBytesFieldSerializer.class)
  private RawBytesField apiSampleDisplayRawBytes;

  /**
   * 抓包网卡
   */
  @JsonProperty("ethx")
  private String ethx;

  /**
   * 应用层协议
   */
  @JsonProperty("proto_app")
  private String protoApp;

  /**
   * 传输层协议
   */
  @JsonProperty("proto_trans")
  private String protoTrans;

  /**
   * 请求内容（字符串形式）
   */
  @JsonIgnore
  private String reqBody;

  /**
   * 请求体内容（byte[]形式，用于序列化时快速写JSON，避免转义带来的性能损失。业务代码一般不使用此字段，此字段用于快速转发）
   *
   * @see RawBytesFieldDeserializer
   */
  @JsonProperty("req_body")
  @JsonSerialize(using = RawBytesFieldSerializer.class)
  @JsonDeserialize(using = RawBytesFieldDeserializer.class)
  private RawBytesField reqBodyRawBytes;

  /**
   * 请求信息长度（字节）
   */
  @JsonProperty("req_len")
  private Long reqLen;

  /**
   * 响应内容（字符串形式）
   */
  @JsonIgnore
  private String rspBody;

  /**
   * 响应体内容（byte[]形式，用于序列化时快速写JSON，避免转义带来的性能损失。业务代码一般不使用此字段，此字段用于快速转发）
   *
   * @see RawBytesFieldDeserializer
   */
  @JsonProperty("rsp_body")
  @JsonSerialize(using = RawBytesFieldSerializer.class)
  @JsonDeserialize(using = RawBytesFieldDeserializer.class)
  private RawBytesField rspBodyRawBytes;

  /**
   * 响应信息长度（字节）
   */
  @JsonProperty("rsp_len")
  private Long rspLen;

  /**
   * 响应时间（微秒）
   */
  @JsonProperty("rsp_time")
  private Long rspTime;

  /**
   * 请求行
   */
  @JsonProperty("req_line")
  private String reqLine;

  /**
   * 响应行
   */
  @JsonProperty("rsp_line")
  private String rspLine;

  /**
   * 会话ID
   */
  @JsonProperty("session_id")
  private String sessionId;

  /**
   * 来源IP(访问者IP)
   */
  @JsonProperty("sip")
  private String sip;

  /**
   * 客户端安全域名
   */
  @JsonProperty("src_ip_domain")
  private String srcIpDomain;

  /**
   * NAT后来源地址 当前版本空
   */
  @JsonProperty("src_trans_ip")
  private String srcTransIp;

  /**
   * 来源MAC(访问者MAC)
   */
  @JsonProperty("smac")
  private String smac;

  /**
   * 来源端口
   */
  @JsonProperty("sport")
  private Integer sport;

  /**
   * vlan ID
   */
  @JsonProperty("vlan_id")
  private String vlanId;

  /**
   * 响应内容是否成功 默认1，成功1，失败0
   */
  @JsonProperty("rsp_success")
  private Integer rspSuccess;

  /**
   * 响应码 字符串，默认空字符串
   */
  @JsonProperty("rsp_code")
  private String rspCode;

  /**
   * HTTP方法 GET/POST
   */
  @JsonProperty("http_method")
  private String httpMethod;

  /**
   * 请求域名 www.baidu.com。取host请求头。如果没有host请求头，就拼接dip:dport
   */
  @JsonProperty("req_domain")
  private String reqDomain;

  /**
   * 请求URL
   */
  @JsonProperty("req_url")
  private String reqUrl;

  /**
   * 请求User-Agent
   */
  @JsonProperty("user_agent")
  private String userAgent;

  /**
   * 响应头Content-Type
   */
  @JsonProperty("content_type")
  private String contentType;

  /**
   * 代理之前的源IP
   */
  @JsonProperty("xff")
  private String xff;

  /**
   * API路径分片 Map(String, String) map字符串 /api/user/1234 - {‘0’:‘api’,‘1’: ‘user’,‘2’: ‘1234’}
   */
  @JsonProperty("api_path_segments")
  private Map<String, String> apiPathSegments;

  /**
   * API类型打标规则主键ID
   */
  @JsonProperty("api_type")
  private List<String> apiType;

  /**
   * API类型打标规则名称
   */
  @JsonProperty("api_type_id")
  private List<String> apiTypeId;

  /**
   * 是否是API审计 0 否 1 是
   */
  @JsonProperty("is_api_audit")
  private Integer isApiAudit;

  /**
   * 登录账号
   */
  @JsonProperty("login_user")
  private String loginUser;

  /**
   * 是否有效账号 0 否 1 是
   */
  @JsonProperty("is_loginsucc_user")
  private Integer isValidLoginUser;

  /**
   * 请求头全部内容，Map(LowCardinality(String), String)
   */
  @JsonProperty("req_header_all")
  private Map<String, String> reqHeaderAll;

  /**
   * 响应头全部内容，Map(LowCardinality(String), String)
   */
  @JsonProperty("rsp_header_all")
  private Map<String, String> rspHeaderAll;

  /**
   * 请求数据标签
   */
  @JsonProperty("req_data_tag_name_all")
  private List<String> reqDataTagNameAll;

  /**
   * 返回数据标签
   */
  @JsonProperty("rsp_data_tag_name_all")
  private List<String> rspDataTagNameAll;

  /**
   * 租户ID，当前版本空
   */
  @JsonProperty("tenant_id")
  private String tenantId;

  /**
   * 访问IP所属地域名称
   */
  @JsonProperty("sip_region_name")
  private String sipRegionName;

  /**
   * 访问IP是否为境外 0 表示非境外 1 表示境外
   */
  @JsonProperty("is_sip_abroad")
  private Integer isSipAbroad;

  /**
   * 目的IP所属地域名称
   */
  @JsonProperty("dip_region_name")
  private String dipRegionName;

  /**
   * 目的IP是否为境外 0 表示非境外 1 表示境外
   */
  @JsonProperty("is_dip_abroad")
  private Integer isDipAbroad;

  /**
   * 是否出境 （sip和dip有且仅有一个不在境内） 0表示未出境 1表示出境
   */
  @JsonProperty("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域 （sip和dip有且仅有一个不在安全域内） 0表示未出域 1表示出域
   */
  @JsonProperty("is_depart_security_domain")
  private Integer isDepartSecurityDomain;

  /**
   * 数据标签名称同主键ID映射
   */
  @JsonProperty("data_tag_name_id_relation")
  private Map<String,String> dataTagNameIdRelation;

  /**
   * 扩展1
   */
  @JsonProperty("ext1")
  private String ext1;

  /**
   * 扩展2
   */
  @JsonProperty("ext2")
  private String ext2;

  /**
   * 扩展3
   */
  @JsonProperty("ext3")
  private String ext3;

  /**
   * 扩展4
   */
  @JsonProperty("ext4")
  private String ext4;

  /**
   * 扩展5
   */
  @JsonProperty("ext5")
  private String ext5;

  /**
   * 扩展6
   */
  @JsonProperty("ext6")
  private String ext6;

  /**
   * 扩展7
   */
  @JsonProperty("ext7")
  private Map<String, String> ext7;

  /**
   * 应用主类别
   */
  @JsonProperty("app_main_class")
  private String appMainClass;

  /**
   * 应用子类别
   */
  @JsonProperty("app_sub_class")
  private String appSubClass;

  /**
   * 应用名称
   */
  @JsonProperty("app_name")
  private String appName;

  /**
   * 日志发生时间的LocalDateTime形式缓存
   */
  @JsonIgnore
  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private LocalDateTime logLocalTimeCache;

  /**
   * 当前对象是否可用
   */
  @JsonIgnore
  private volatile boolean eventAvailable;

  /**
   * 数据标签值数量总和
   */
  @JsonProperty("data_tag_num")
  private Long dataTagNum;

  /**
   * API主键ID
   */
  @JsonProperty("api_id")
  private String apiId;

  /**
   * 账号主键ID
   */
  @JsonProperty("account_id")
  private String accountId;

  /**
   * 应用主键ID
   */
  @JsonProperty("app_id")
  private Long appId;

  /**
   * 应用哈希key
   */
  @JsonProperty("app_hash_key")
  private Long appHashKey;

  /**
   * 应用是否为新应用 false - 非新增 true - 新增
   */
  @JsonProperty("app_is_new")
  private Boolean appIsNew;

  AbstractLogEvent() {
  }


  public String getApiSampleDisplay() {
    if (this.apiSampleDisplay != null) {
      return this.apiSampleDisplay;
    }
    if (this.apiSampleDisplayRawBytes != null) {
      this.apiSampleDisplay = this.apiSampleDisplayRawBytes.getStringFromJsonRawBytes();
    }

    return apiSampleDisplay;
  }


  public String getReqBody() {
    if (this.reqBody != null) {
      return this.reqBody;
    }
    if (this.reqBodyRawBytes != null) {
      this.reqBody = this.reqBodyRawBytes.getStringFromJsonRawBytes();
    }

    return reqBody;
  }


  public String getRspBody() {
    if (this.rspBody != null) {
      return this.rspBody;
    }
    if (this.rspBodyRawBytes != null) {
      this.rspBody = this.rspBodyRawBytes.getStringFromJsonRawBytes();
    }

    return this.rspBody;
  }


  /**
   * 获取日志发生时间（转为LocalDateTime对象）
   *
   * @return java.time.LocalDateTime 日志发生时间的LocalDateTime表示
   *
   * @author spike.wang
   * @date 2022/6/30 16:00
   */
  public LocalDateTime getLogLocalTime() {
    if (this.logLocalTimeCache == null) {
      //不加任何的锁，此处多次初始化带来的性能开销不大，且概率较小，不考虑并发情况下的多次初始化的问题
      long logTimeMs = TimeUnit.MICROSECONDS.toMillis(this.eventTime);
      this.logLocalTimeCache = LocalDateTimeUtil.of(logTimeMs);
    }
    return this.logLocalTimeCache;
  }

  /**
   * 获取请求头中的值。如果一个请求中有多个相同的头，则此处为最后一个的值
   *
   * @param headerName 请求头名称
   *
   * @return java.lang.String 请求头的值
   *
   * @author spike.wang
   * @date 2024/3/7 11:11
   */
  public String getReqHeaderValue(String headerName) {
    return MapUtil.getStr(this.getReqHeaderAll(), headerName);
  }

  /**
   * 获取响应头中的值。如果一个响应中有多个相同的头，则此处为最后一个的值
   *
   * @param headerName 响应头名称
   *
   * @return java.lang.String 响应头的值
   *
   * @author spike.wang
   * @date 2024/3/7 11:12
   */
  public String getRspHeaderValue(String headerName) {
    return MapUtil.getStr(this.getRspHeaderAll(), headerName);
  }

  /**
   * 获取请求头中的值，匹配时忽略头名称的大小写。如果一个请求头中同一个大小写的情况下有多个值，则取最后一个值，如果不同大小写有多个值则无法保证顺序只取一个值
   *
   * @param headerName 请求头名称
   *
   * @return java.lang.String 请求头的值
   *
   * @author spike.wang
   * @date 2024/3/7 11:14
   */
  public String getReqHeaderValueIgnoreCase(String headerName) {
    return this.getMapValueIgnoreCase(this.getReqHeaderAll(), headerName);
  }

  /**
   * 获取响应头中的值，匹配时忽略头名称的大小写。如果一个响应头中同一个大小写的情况下有多个值，则取最后一个值，如果不同大小写有多个值则无法保证顺序只取一个值
   *
   * @param headerName 响应头名称
   *
   * @return java.lang.String 响应头的值
   *
   * @author spike.wang
   * @date 2024/3/7 11:16
   */
  public String getRspHeaderValueIgnoreCase(String headerName) {
    return this.getMapValueIgnoreCase(this.getRspHeaderAll(), headerName);
  }

  /**
   * 获取Map中的值，匹配key的时候不区分大小写。方法在匹配时一边匹配一边转大小写，匹配到第一个符合条件时即返回。期望调用的次数很少，因此不再保存转大小写结果
   *
   * @param mapKey  要查找的map的key
   * @param mapping 要从哪个map中查找
   *
   * @return java.lang.String 查到的数据，可能为空
   *
   * @author spike.wang
   * @date 2024/3/7 11:09
   */
  private String getMapValueIgnoreCase(Map<String, String> mapping, String mapKey) {
    return Optional.ofNullable(mapping)
        .stream()
        .map(Map::entrySet)
        .flatMap(Set::stream)
        .filter(entry -> mapKey.equalsIgnoreCase(entry.getKey()))
        .findFirst()
        .map(Entry::getValue)
        .orElse(null);
  }

  /**
   * 把日志模板中的标签替换成当前日志对象中的值
   *
   * @param template 日志模板
   *
   * @return java.lang.String 模板替换后的结果
   *
   * @author spike.wang
   * @date 2022/7/14 11:19
   */
  public String replaceTemplate(String template) {
    StringSubstitutor stringSubstitutor = new StringSubstitutor(this::lookupTemplateKey);

    return stringSubstitutor.replace(template);
  }

  /**
   * 把日志模板中的标签替换成当前日志对象中的值
   *
   * @param template         日志模板
   * @param variableResolver 替换规则
   *
   * @return java.lang.String 模板替换后的结果
   *
   * @author spike.wang
   * @date 2022/7/14 11:19
   */
  public String replaceTemplate(String template, StringLookup variableResolver) {
    StringSubstitutor stringSubstitutor = new StringSubstitutor(variableResolver);

    return stringSubstitutor.replace(template);
  }

  /**
   * 查找模板标签对应的值
   *
   * @param key 模板标签key
   *
   * @return java.lang.String 模板标签对应的结果
   *
   * @author spike.wang
   * @date 2022/7/14 11:20
   * @see org.apache.commons.text.lookup.StringLookup
   */
  public abstract String lookupTemplateKey(String key);

  /**
   * 查找模板通用标签对应的值
   *
   * @param key 模板标签key
   *
   * @return java.lang.Object 模板标签对应的结果
   *
   * @author spike.wang
   * @date 2022/7/14 11:20
   * @see org.apache.commons.text.lookup.StringLookup
   */
  public Object lookupTemplateCommonKey(String key) {
    Object value;
    switch (key) {
      //这里不使用Map，而直接使用switch，性能也不差，而且方便将来定制化、JIT优化等操作
      case AbstractLogTag.LOG_TYPE:
        value = this.getLogType().getTypeCode();
        break;

      case AbstractLogTag.EVENT_TIME:
        value = this.getEventTime();
        break;

      case AbstractLogTag.PROTO_TRANS:
        value = this.getProtoTrans();
        break;

      case AbstractLogTag.PROTO_APP:
        value = this.getProtoApp();
        break;

      case AbstractLogTag.ETHX:
        value = this.getEthx();
        break;

      case AbstractLogTag.SESSION_ID:
        value = this.getSessionId();
        break;

      case AbstractLogTag.VLAN_ID:
        value = this.getVlanId();
        break;

      case AbstractLogTag.SMAC:
        value = this.getSmac();
        break;

      case AbstractLogTag.SIP:
        value = this.getSip();
        break;

      case AbstractLogTag.SRC_TRANS_IP:
        value = this.getSrcTransIp();
        break;

      case AbstractLogTag.SPORT:
        value = this.getSport();
        break;

      case AbstractLogTag.HTTP_METHOD:
        value = this.getHttpMethod();
        break;

      case AbstractLogTag.REQ_DOMAIN:
        value = this.getReqDomain();
        break;

      case AbstractLogTag.REQ_URL:
        value = this.getReqUrl();
        break;

      case AbstractLogTag.USER_AGENT:
        value = this.getUserAgent();
        break;

      case AbstractLogTag.XFF:
        value = this.getXff();
        break;

      case AbstractLogTag.LOGIN_USER:
        value = this.getLoginUser();
        break;

      case AbstractLogTag.API_PATH_SEGMENTS:
        value = this.getApiPathSegments();
        break;

      case AbstractLogTag.API_TYPE:
        value = this.getApiType();
        break;

      case AbstractLogTag.REQ_LEN:
        value = this.getReqLen();
        break;

      case AbstractLogTag.REQ_LINE:
        value = this.getReqLine();
        break;

      case AbstractLogTag.REQ_HEADER_ALL:
        value = this.getReqHeaderAll();
        break;

      case AbstractLogTag.REQ_BODY:
        value = this.getReqBody();
        break;

      case AbstractLogTag.DMAC:
        value = this.getDmac();
        break;

      case AbstractLogTag.DIP:
        value = this.getDip();
        break;

      case AbstractLogTag.DPORT:
        value = this.getDport();
        break;

      case AbstractLogTag.RSP_LEN:
        value = this.getRspLen();
        break;

      case AbstractLogTag.RSP_LINE:
        value = this.getRspLine();
        break;

      case AbstractLogTag.RSP_HEADER_ALL:
        value = this.getRspHeaderAll();
        break;

      case AbstractLogTag.RSP_BODY:
        value = this.getRspBody();
        break;

      case AbstractLogTag.RSP_CODE:
        value = this.getRspCode();
        break;

      case AbstractLogTag.RSP_TIME:
        value = this.getRspTime();
        break;

      case AbstractLogTag.RSP_SUCCESS:
        value = this.getRspSuccess();
        break;

      case AbstractLogTag.CONTENT_TYPE:
        value = this.getContentType();
        break;

      case AbstractLogTag.DATA_TAG_LEVEL:
        value = this.getDataTagLevel();
        break;

      case AbstractLogTag.DATA_LEVEL:
        value = this.getDataLevel();
        break;

      case AbstractLogTag.TENANT_ID:
        value = this.getTenantId();
        break;

      case AbstractLogTag.SIP_REGION_NAME:
        value = this.getSipRegionName();
        break;

      case AbstractLogTag.IS_SIP_ABROAD:
        value = this.getIsSipAbroad();
        break;

      case AbstractLogTag.DIP_REGION_NAME:
        value = this.getDipRegionName();
        break;

      case AbstractLogTag.IS_DIP_ABROAD:
        value = this.getIsDipAbroad();
        break;

      case AbstractLogTag.IS_DEPART_FRONTIER:
        value = this.getIsDepartFrontier();
        break;

      case AbstractLogTag.IS_DEPART_SECURITY_DOMAIN:
        value = this.getIsDepartSecurityDomain();
        break;

      case AbstractLogTag.EXT_1:
        value = this.getExt1();
        break;

      case AbstractLogTag.EXT_2:
        value = this.getExt2();
        break;

      case AbstractLogTag.EXT_3:
        value = this.getExt3();
        break;

      case AbstractLogTag.EXT_4:
        value = this.getExt4();
        break;

      case AbstractLogTag.EXT_5:
        value = this.getExt5();
        break;

      case AbstractLogTag.EXT_6:
        value = this.getExt6();
        break;

      case AbstractLogTag.EXT_7:
        value = this.getExt7();
        break;

      case AbstractLogTag.EVENT_TIME_FMT:
        value = DATE_TIME_FORMATTER.format(this.getLogLocalTime());
        break;

      case AbstractLogTag.DATA_TAG_LIST:
        value = this.getDataTagLevel() == null ? Collections.emptySet() : this.getDataTagLevel().keySet();
        break;

      case AbstractLogTag.REQ_DATA_TAG_NAME_ALL:
        value = this.getReqDataTagNameAll();
        break;

      case AbstractLogTag.RSP_DATA_TAG_NAME_ALL:
        value = this.getRspDataTagNameAll();
        break;

      case AbstractLogTag.FULL_REQ_PATH:
        value = this.buildFullReqPath();
        break;

      default:
        value = this.lookupMapField(key);
        break;
    }
    return value;
  }

  /**
   * 构建接口返回数据条数
   * @return String
   */
  protected int buildDataTagHitsMd5MaxCount(Map<String, List<String>> tags) {
    int size = 0;
    if (tags != null){
      for (Map.Entry<String, List<String>> entry : tags.entrySet()) {
        if (entry.getValue() != null) {
          size = Math.max(entry.getValue().size(),size);
        }
      }
    }
    return size;
  }

  /**
   * 构建接口名称
   * @return String
   */
  private String buildFullReqPath() {
    String path = this.getReqUrl();
    if (this.getReqUrl() != null && this.getReqUrl().contains(StringPool.QUESTION_MARK)) {
      try {
        String proto = this.getProtoApp() == null ? "http" : this.getProtoApp();
        URL url = new URI(proto + "://" + this.getReqDomain() + this.getReqUrl()).toURL();
        path = url.getPath();
      } catch (Exception e) {
        path = reqUrl.substring(0,reqUrl.indexOf(StringPool.QUESTION_MARK));
      }
    }
    return this.getProtoApp() + "://" + this.getReqDomain() + path;
  }

  /**
   * 查找Map子级模板标签。如果标签为rspContent.xxx或reqContent.xxx，则自动解析rspContent和reqContent中的JSON内容，按JSONpath取对应的值
   *
   * @param key 模板标签
   *
   * @return java.lang.String 模板标签对应的值
   *
   * @author spike.wang
   * @date 2022/7/14 11:27
   */
  private String lookupMapField(String key) {
    Map<String, String> mapField;
    String mapKey;
    if (key.startsWith(AbstractLogTag.REQ_HEADER_ALL + ".")) {
      mapField = this.getReqHeaderAll();
      mapKey = key.substring(AbstractLogTag.REQ_HEADER_ALL.length() + 1);
    } else if (key.startsWith(AbstractLogTag.RSP_HEADER_ALL + ".")) {
      mapField = this.getRspHeaderAll();
      mapKey = key.substring(AbstractLogTag.RSP_HEADER_ALL.length() + 1);
    } else if (key.startsWith(AbstractLogTag.EXT_7 + ".")) {
      mapField = this.getExt7();
      mapKey = key.substring(AbstractLogTag.EXT_7.length() + 1);
    } else {
      return "";
    }

    return mapField.getOrDefault(mapKey, "");
  }

  /**
   * 返回安全的字符串：null转为空字符串，$符转义，json格式转义，列表转为逗号连接
   *
   * @param value 待转换的值
   *
   * @author spike.wang
   * @date 2019/11/29 21:20
   */
  public static String safeString(Object value) {
    if (value == null) {
      return StringPool.EMPTY;
    }
    String valueString;
    if (value instanceof Map) {
      valueString = JacksonUtil.writeJson(value);
    } else if (value instanceof List || value instanceof Set) {
      Iterable<?> iterable = (Iterable<?>) value;
      StringJoiner stringJoiner = new StringJoiner(",");
      for (Object o : iterable) {
        stringJoiner.add(o.toString());
      }
      valueString = stringJoiner.toString();
    } else {
      valueString = value.toString();
    }

    valueString = valueString.replace("$", "$$");
    valueString = ESCAPE_JSON.translate(valueString);

    return valueString;
  }

  /**
   * 清除日志事件中的信息，释放内存（不会清除处理状态）。所有子类在继承此方法时必须调用一次父类方法，完成父类方法的清理
   *
   * @author spike.wang
   * @date 2022/5/26 16:04
   */
  public void clear() {
    this.logType = null;
    this.dip = null;
    this.dmac = null;
    this.dport = null;
    this.dataTagLevel = null;
    this.dataLevel = null;
    this.ethx = null;
    this.protoApp = null;
    this.protoTrans = null;
    this.reqBody = null;
    this.reqBodyRawBytes = null;
    this.reqLen = null;
    this.rspBody = null;
    this.rspBodyRawBytes = null;
    this.rspLen = null;
    this.reqLine = null;
    this.rspLine = null;
    this.rspTime = null;
    this.sessionId = null;
    this.sip = null;
    this.srcTransIp = null;
    this.smac = null;
    this.sport = null;
    this.eventTime = null;
    this.vlanId = null;
    this.rspSuccess = null;
    this.rspCode = null;
    this.httpMethod = null;
    this.reqDomain = null;
    this.reqUrl = null;
    this.userAgent = null;
    this.contentType = null;
    this.loginUser = null;
    this.apiPathSegments = null;
    this.apiType = null;
    this.xff = null;
    this.reqHeaderAll = null;
    this.rspHeaderAll = null;
    this.sipRegionName = null;
    this.isSipAbroad = null;
    this.dipRegionName = null;
    this.isDipAbroad = null;
    this.isDepartFrontier = null;
    this.isDepartSecurityDomain = null;
    this.tenantId = null;
    this.ext1 = null;
    this.ext2 = null;
    this.ext3 = null;
    this.ext4 = null;
    this.ext5 = null;
    this.ext6 = null;
    this.ext7 = null;
    this.logLocalTimeCache = null;
    this.appMainClass = null;
    this.appSubClass = null;
    this.apiId = null;
    this.appId = null;
    this.srcIpDomain = null;
    this.destIpDomain = null;
    this.topicType = null;
    this.accountId = null;
    this.apiSampleDisplay = null;
    this.apiSampleDisplayRawBytes = null;
  }

  /**
   * 获取此日志的唯一标识ID
   *
   * @return java.lang.Long 此日志的唯一标识ID
   *
   * @author spike.wang
   * @date 2022/5/26 16:05
   */
  public abstract Long getId();

}
