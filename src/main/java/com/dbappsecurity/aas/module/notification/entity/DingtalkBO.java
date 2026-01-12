package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName DingtalkBO.java
 * @createTime 2022/7/14 21:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class DingtalkBO extends DingtalkConfig {

  /**
   * 钉钉消息发送到人/提醒人(英文逗号隔开)
   */
  @CommaList
  private String dingtalkTo;

  /**
   * 钉钉消息体
   */
  @NotEmpty(message = "钉钉发送消息内容不能为空")
  private String dingtalkBody;

}
