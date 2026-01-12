package com.dbappsecurity.aas.module.log.delivery.task.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 日志外送任务 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LogDeliveryTaskVO extends LogDeliveryTask {

  /**
   * 日志外送接口名称
   */
  private String logDeliveryInfName;

  /**
   * 日志外送创建时间
   */
  
  private LocalDateTime logDeliveryTaskCreateTime;

}
