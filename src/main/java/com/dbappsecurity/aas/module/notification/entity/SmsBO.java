package com.dbappsecurity.aas.module.notification.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName SmsBO.java
 * @createTime 2022/7/14 22:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class SmsBO extends SmsConfig {

  /**
   * 短信发送发到人(英文逗号隔开)
   */
  @CommaList
  @NotBlank(message = "短信发送人不能为空")
  private String smsTo;

  /**
   * 短信消息内容
   */
  @NotEmpty(message = "短信发送内容不能为空")
  private String smsBody;

}
