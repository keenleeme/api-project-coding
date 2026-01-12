package com.dbappsecurity.aas.module.sensitive.shield.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 敏感数据删除传输 类
 *
 * @author zhen.li
 * @ClassName SensitiveShieldDelDTO.java
 * @createTime 2025/2/17 17:21:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SensitiveShieldDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -5424539477095973221L;

  /**
   * 敏感数据掩码ID
   */
  @CommaStr2List
  private List<Long> sensitiveShieldId;

}
