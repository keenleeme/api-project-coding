package com.dbappsecurity.aas.module.risk.behavior.entity.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险主体信息前端视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyInfoViewConfig.java
 * @createTime 2023/1/5 19:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class RiskBehaviorBodyInfoViewConfig extends RiskBehaviorBodyInfoConfig {
  /**
   * 网段名称
   */
  private String ipDictName;
  /**
   * 网段ID
   */
  private String ipDictId;
  /**
   * 部门名称
   */
  private String departmentName;
  /**
   * 账号资源ID
   */
  private String accountId;
  /**
   * 数据标签信息
   */
  private String dataTagName;
}
