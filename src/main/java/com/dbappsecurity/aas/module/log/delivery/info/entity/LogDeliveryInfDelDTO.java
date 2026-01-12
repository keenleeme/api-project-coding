package com.dbappsecurity.aas.module.log.delivery.info.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 日志外送接口删除传输类
 *
 * @author zhen.li
 * @ClassName LogDeliveryInfDelDTO.java
 * @createTime 2025/2/17 15:09:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class LogDeliveryInfDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -7570161479720436726L;

  /**
   * 日志外送接口ID
   */
  @CommaStr2List
  private List<Long> logDeliveryInfId;

}
