package com.dbappsecurity.aas.module.notification.entity.config;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 钉钉通知配置
 *
 * @author spike.wang
 * @ClassName DingtalkActionConfig.java
 * @createTime 2022/7/13 15:29:00
 */
@Data
@Accessors(chain = true)
public class DingtalkNotificationConfig implements Serializable {

  /**
   * 钉钉消息发送到人/提醒人
   */
  private String dingtalkTo;

  /**
   * 钉钉消息模板
   */
  private String dingtalkTemplate;

}
