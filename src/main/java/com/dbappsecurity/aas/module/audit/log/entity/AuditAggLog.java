package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 审计日志数据聚合
 *
 * @author zhen.li
 * @ClassName AuditAggLog.java
 * @createTime 2023/10/10 11:23:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "log_audit_agg")
public class AuditAggLog extends Model<AuditAggLog> {

  @Serial
  private static final long serialVersionUID = 4882005064958578416L;

  /**
   * 日志主键ID
   */
  @TableId(value = "audit_id", type = IdType.ASSIGN_ID)
  private Long auditId;

  /**
   * 发生时间（Unix时间戳毫秒）
   */
  @TableField("event_time")
  private Long eventTime;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private Long apiId;

  /**
   * 应用资源ID
   */
  @TableField("app_id")
  private Long appId;

  /**
   * 应用层协议
   */
  @TableField("proto_app")
  private String protoApp;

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
   * API接口路径
   */
  @TableField("api_path")
  private String apiPath;

  /**
   * 登录账号
   */
  @TableField("login_user")
  private String loginUser;

  /**
   * API 类型
   */
  @TableField("api_type")
  private String apiType;

  /**
   * 响应码
   */
  @TableField("rsp_code")
  private String rspCode;

  /**
   * 物化字段：目的IP端口 "127.0.0.1_55017"
   */
  @TableField("dip_port")
  private String dipPort;

  public static final String AUDIT_ID = "audit_id";

  public static final String EVENT_TIME = "event_time";

  public static final String API_ID = "api_id";

  public static final String APP_ID = "app_id";

  public static final String PROTO_APP = "proto_app";

  public static final String SIP = "sip";

  public static final String SRC_TRANS_IP = "src_trans_ip";

  public static final String DIP = "dip";

  public static final String SPORT = "sport";

  public static final String DPORT = "dport";

  public static final String HTTP_METHOD = "http_method";

  public static final String REQ_DOMAIN = "req_domain";

  public static final String REQ_URL = "req_url";

  public static final String API_PATH = "api_path";

  public static final String LOGIN_USER = "login_user";

  public static final String API_TYPE = "api_type";

  public static final String RSP_CODE = "rsp_code";

  public static final String DIP_PORT = "dip_port";

  @Override
  public Serializable pkVal() {
    return this.eventTime;
  }

  public static AuditAggLog convert(AuditLogEvent auditLog, ResApiIncrement resApiIncrement, String appId) {
    AuditAggLog auditAggLog = new AuditAggLog();
    String apiPath = ApiPathSegmentUtils.rebuildPathFromSegments(auditLog.getApiPathSegments());
    auditAggLog.setApiId(resApiIncrement.getApiId())
        .setAppId(Long.valueOf(appId))
        .setDipPort(auditLog.getDip() + "_" + auditLog.getDport())
        .setAuditId(auditLog.getAuditId())
        .setEventTime(auditLog.getEventTime())
        .setProtoApp(auditLog.getProtoApp())
        .setSip(auditLog.getSip())
        .setSport(auditLog.getSport())
        .setSrcTransIp(auditLog.getSrcTransIp())
        .setDip(auditLog.getDip())
        .setDport(auditLog.getDport())
        .setHttpMethod(auditLog.getHttpMethod())
        .setReqDomain(auditLog.getReqDomain())
        .setRspCode(auditLog.getRspCode())
        .setLoginUser(auditLog.getLoginUser())
        .setReqUrl(apiPath)
        .setApiPath(apiPath)
        .setApiType(CollUtil.isEmpty(auditLog.getApiType()) ? "" : CollUtil.join(auditLog.getApiType(), StrPool.COMMA));
    return auditAggLog;
  }

  public static AuditAggLog convert(AuditLogEvent auditLog, Long apiId, String appId) {
    AuditAggLog auditAggLog = new AuditAggLog();
    String apiPath = ApiPathSegmentUtils.rebuildPathFromSegments(auditLog.getApiPathSegments());
    auditAggLog.setApiId(apiId)
        .setAppId(Long.valueOf(appId))
        .setDipPort(auditLog.getDip() + "_" + auditLog.getDport())
        .setAuditId(auditLog.getAuditId())
        .setEventTime(auditLog.getEventTime())
        .setProtoApp(auditLog.getProtoApp())
        .setSip(auditLog.getSip())
        .setSport(auditLog.getSport())
        .setSrcTransIp(auditLog.getSrcTransIp())
        .setDip(auditLog.getDip())
        .setDport(auditLog.getDport())
        .setHttpMethod(auditLog.getHttpMethod())
        .setReqDomain(auditLog.getReqDomain())
        .setRspCode(auditLog.getRspCode())
        .setLoginUser(auditLog.getLoginUser())
        .setReqUrl(apiPath)
        .setApiPath(apiPath)
        .setApiType(CollUtil.isEmpty(auditLog.getApiType()) ? "" : CollUtil.join(auditLog.getApiType(), StrPool.COMMA));
    return auditAggLog;
  }

}
