package com.dbappsecurity.aas.module.log.delivery.task.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 日志外送任务删除传输类
 *
 * @author zhen.li
 * @ClassName LogDeliveryTaskDelDTO.java
 * @createTime 2025/2/17 15:48:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class LogDeliveryTaskDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -7114395336316476888L;

  /**
   * 日志外送任务ID，多个ID之间用逗号(,)间隔
   */
  @CommaStr2List
  private List<Long> logDeliveryTaskId;

}
