package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 通知分组配置删除传输类
 *
 * @author zhen.li
 * @ClassName NotificationGroupDelDTO.java
 * @createTime 2025/2/18 11:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class NotificationGroupDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 2565240121954993311L;

  /**
   * 通知分组配置ID
   */
  @CommaStr2List
  private List<Long> notificationGroupId;

}
