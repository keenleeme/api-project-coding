package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险应用IP端口关联
 *
 * @author zhen.li
 * @ClassName RiskBehaviorAppIpPortRelation.java
 * @createTime 2023/12/26 10:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorAppIpPortRelation implements Serializable {

  private static final long serialVersionUID = -2847833219304635937L;

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

  /**
   * 应用IP
   */
  private String appIp;

  /**
   * 应用端口
   */
  private Integer appPort;

  /**
   * 应用ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用状态
   */
  private ResStatusEnum appStatus;

}
