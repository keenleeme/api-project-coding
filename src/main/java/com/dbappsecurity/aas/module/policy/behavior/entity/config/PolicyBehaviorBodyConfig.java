package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为风险策略主题信息配置格格式类
 * @author stream.shen
 * @ClassName PolicyBehaviorBody.java
 * @createTime 2023/2/2 16:46:00
 */
@Data
@Accessors(chain = true)
public class PolicyBehaviorBodyConfig {

  /**
   * 一级选项，行为主体类别
   */
  private PolicyBehaviorBodyClassEnum bodyDimensionClass;

  /**
   * 行为主体为ip 时的二级选项
   */
  private IpMethodEnum ipMethod;

  /**
   *
   */
  private List<String> ipDictIdList;

  /**
   *
   */
  private String ipExpression;

  /**
   * single/24-hour/60-minute 触发频次 单次 single，小时 ?-hour，分钟 ?-minute
   */
  private String triggerFrequency;

  /**
   * 账号匹配方式
   */
  private AccountMethodEnum accountMethod;

  /**
   *
   */
  private List<String> accountIdList;

}
