package com.dbappsecurity.aas.module.notification.entity.config;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 脆弱性 和 行为 策略 通知配置实体
 *
 * <br>
 * {
 *     "dingtalkNotificationGroupIdList": [],
 *     "mailNotificationGroupIdList": [],
 *     "smsNotificationGroupIdList": []
 * }
 *
 * @author stream.shen
 * @ClassName PolicyNotificationGroupConfig.java
 * @createTime 2022/12/20 10:43:00
 */
@Data
@Accessors(chain = true)
public class PolicyNotificationGroupConfig implements Serializable {

  /**
   * 钉钉分组配置主键ID集合
   */
  private List<String>  dingtalkNotificationGroupIdList;

  /**
   * 邮件分组配置主键ID集合
   */
  private List<String>  mailNotificationGroupIdList;

  /**
   * 短信分组配置主键ID集合
   */
  private List<String>  smsNotificationGroupIdList;

}
