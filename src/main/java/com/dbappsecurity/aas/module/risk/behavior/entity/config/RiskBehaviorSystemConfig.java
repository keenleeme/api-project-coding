package com.dbappsecurity.aas.module.risk.behavior.entity.config;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 行为风险相关系统配置(仅用于后端代码配置)
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHLLConfig.java
 * @createTime 2023/5/11 16:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class RiskBehaviorSystemConfig {

  public static final String CONFIG_GROUP = "riskBehavior";

  /**
   * 行为风险详情-风险性分析id集合分割数量
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskBehaviorIdsSpiltSize")
  private Integer riskBehaviorIdsSpiltSize;

  /**
   * 行为风险初始化ip和port关系表是否启用 开关 enable-开启 disable-关闭
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskBehaviorIpPortRelationInitEnable")
  private String riskBehaviorIpPortRelationInitEnable;

  /**
   * 行为风险ID和API资源ID关系表初始化是否启用 开关 enable-开启 disable-关闭
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskBehaviorResApiRelationInitEnable")
  private String riskBehaviorResApiRelationInitEnable;

  /**
   * 行为风险用户画像分析周期 默认改成1天
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskBehaviorUserPortraitAnalysisPeriod")
  private Integer riskBehaviorUserPortraitAnalysisPeriod;

}
