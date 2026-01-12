package com.dbappsecurity.aas.module.aidsc;

import com.dbappsecurity.aas.common.json.CommaList;
import java.io.Serializable;
import java.util.List;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Aidsc平台添加例外规则实体类
 *
 * @author stream.shen
 * @ClassName AidscIgnoreRuleBO.java
 * @createTime 2023/3/14 9:58:00
 */
@Data
@Accessors(chain = true)
public class AidscIgnoreRuleBO implements Serializable {

  /**
   * 策略主键ID
   */
  @CommaList
  @NotEmpty(message = "策略ID不能为空")
  private String policyId;

  /**
   * 例外账号集合
   */
  private List<IgnoreAccount> ignoreAccountList;

  /**
   * 例外ip集合
   */
  private List<String> ignoreIpList;

}
