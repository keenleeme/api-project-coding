package com.dbappsecurity.aas.module.log.delivery.main.config;

import com.cloudbees.syslog.Facility;
import com.cloudbees.syslog.MessageFormat;
import com.cloudbees.syslog.Severity;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * syslog相关配置
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName SyslogConfigDetail.java
 * @Description syslog相关配置
 * @createTime 2020/4/22 10:31:00
 */
@Data
@NoArgsConstructor
public class SyslogConfigDetail implements Serializable {

  /**
   * 发送协议：TCP
   */
  public static final String PROTOCOL_TCP = "TCP";

  /**
   * 发送协议：UDP
   */
  public static final String PROTOCOL_UDP = "UDP";


  /**
   * syslog服务器地址
   */
  @NonNull
  private String syslogServerHost;
  /**
   * syslog服务端端口
   */
  @NonNull
  private Integer syslogServerPort;
  /**
   * syslog协议类型（TCP、UDP）
   */
  @NonNull
  private String syslogProtocol;
  /**
   * syslog使用的hostname
   */
  private String syslogHostname;
  /**
   * 消息格式（RFC_3164、RFC_5424、RFC_5425）
   */
  private MessageFormat syslogMessageFormat;
  /**
   * syslog的应用名称
   */
  private String syslogAppName;
  /**
   * 程序模块编码
   */
  private Facility facilityCode;
  /**
   * 严重等级
   */
  private Severity severityCode;
  /**
   * 是否启用TLS，true-启用 false-禁用
   */
  private boolean TLSEnable;

}
