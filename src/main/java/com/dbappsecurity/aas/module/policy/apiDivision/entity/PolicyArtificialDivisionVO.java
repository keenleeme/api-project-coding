package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人工划分策略列表展示VO
 *
 * @author zhen.li
 * @ClassName PolicyArtificialDivisionVO.java
 * @createTime 2024/1/11 11:08:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class PolicyArtificialDivisionVO extends PolicyArtificialDivision {

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * API接口路径
   */
  private String apiPath;

  /**
   * API名称
   */
  private String apiName;

  /**
   * 应用名称
   */
  private String appName;

}
