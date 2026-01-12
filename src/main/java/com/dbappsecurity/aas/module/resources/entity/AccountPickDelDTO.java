package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号提取配置删除传输类
 *
 * @author zhen.li
 * @ClassName AccountPickDelDTO.java
 * @createTime 2025/2/18 14:28:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountPickDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 5944443890654813160L;

  /**
   * 账号提取配置ID
   */
  @CommaList
  @NotBlank(message = "账号提取配置ID不能为空")
  private String accountPickId;

}
