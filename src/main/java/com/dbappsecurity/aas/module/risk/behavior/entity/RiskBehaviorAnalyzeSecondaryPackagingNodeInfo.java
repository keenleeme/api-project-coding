package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为风险分析二次封装链路图节点信息类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAnalyzeSecondaryPackagingNodeInfo.java
 * @createTime 2023/3/21 15:14:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAnalyzeSecondaryPackagingNodeInfo implements Serializable {

  /**
   * 节点类别 app body
   */
  private String nodeClass;

  /**
   * 主体名称
   */
  private String bodyName;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   *
   */
  private String dip;

  /**
   * 应用端口
   */
  private String dport;

}
