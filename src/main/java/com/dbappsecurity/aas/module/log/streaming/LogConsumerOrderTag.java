package com.dbappsecurity.aas.module.log.streaming;

/**
 * 日志消费模块顺序标识类
 *
 * @author stream.shen
 * @ClassName LogConsumerOrderTag.java
 * @createTime 2024/7/4 11:24:00
 */
public class LogConsumerOrderTag {


  /**
   * 告警入库消费顺序标识
   */
  public static final int SECURITY_RISK = -1;

  /**
   * 资源入库消费顺序标识
   */
  public static final int RESOURCE = -1;

  /**
   * API样例数据消费顺序标识
   */
  public static final int API_SAMPLE = 0;

  /**
   * AIDSC/数管平台日志外送消费顺序标识
   */
  public static final int AIDSC_LOG_DELIVERY = 1;

  /**
   * AILPHA平台日志外送消费顺序标识
   */
  public static final int AILPHA_LOG_DELIVERY = 2;

  /**
   * 日志外送消费顺序标识
   */
  public static final int LOG_DELIVERY = 3;

  /**
   * 恒脑风险研判消费顺序标识
   */
  public static final int HENGNAO_RISK_JUDGE = 4;

  /**
   * 告警通知消费顺序标识
   */
  public static final int ALARM_LOG_NOTIFICATION = 5;

}
