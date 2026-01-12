package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险应用访问分布视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAppDistributionVO.java
 * @createTime 2022/12/27 20:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorAppDistributionVO implements Serializable {


  /**
   * 行为风险应用资源ID
   */
  private String riskBehaviorAppId;

  /**
   * 行为风险应用资源名称
   */
  private String riskBehaviorAppName;

  /**
   * 行为风险应用资源状态
   */
  private String riskBehaviorAppStatus;

  /**
   * 行为风险应用资源数量
   */
  private Long riskBehaviorAppNum;

  /**
   * 行为风险应用资源IP和端口集合
   */
  private String dipPort;

}
