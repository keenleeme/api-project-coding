package com.dbappsecurity.aas.common.enums;

/**
 * 事件监听器序号枚举
 *
 * @author spike.wang
 * @ClassName EventListenerOrders.java
 * @createTime 2023/5/11 22:38:00
 */
public class EventListenerOrders {


  private EventListenerOrders(){}

  /**
   * Kafka 关闭监听器顺序
   */
  public static final int CLOSE_KAFKA = 0;

  /**
   * Kafka 开启监听器顺序
   */
  public static final int START_KAFKA = 0;

  /**
   * Disruptor关闭监听器顺序
   */
  public static final int CLOSE_DISRUPTOR = 1;

  /**
   * 各种资源统计关闭顺序
   */
  public static final int CLOSE_STATICS_ALL_RES = 1;

  /**
   * 各种资源入库关闭监听器顺序
   */
  public static final int CLOSE_SINK_ALL_RES = 2;


  /**
   * API类型打标数据清除
   */
  public static final  int CLOSE_CLEAR_HISTORY_API_TYPE = 3;

  /**
   * 外送资产到AiDsc
   */
  public static final int CLOSE_AIDSC_RES_DELIVERY = 4;
}
