package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 例外规则配置格格式类
 *
 * @author stream.shen
 * @ClassName PolicyIgnoreRuleConfig.java
 * @createTime 2022/12/29 15:02:00
 */
@Data
@Accessors(chain = true)
public class PolicyIgnoreRuleConfig {

  /**
   * 策略例外规则类别
   */
  private PolicyIgnoreRuleClassEnum ignoreRuleClass;

  /**
   * 例外规则配置来源： system系统自动 user用户添加
   */
  private SourceEnum ignoreRuleSource;

  /**
   * 例外信息集合，包含主键ID或IP
   */
  private List<String> ignoreValueList;

}
