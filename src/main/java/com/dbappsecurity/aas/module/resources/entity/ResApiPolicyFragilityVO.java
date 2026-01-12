package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import java.util.List;
import lombok.Data;

/**
 * API资源关联脆弱性风险策略视图类
 *
 * @author stream.shen
 * @ClassName ResApiPolicyFragilityVO.java
 * @createTime 2024/7/2 9:22:00
 */
@Data
public class ResApiPolicyFragilityVO {

  /**
   * API资源主键ID
   */
  private String apiId;

  /**
   * 低等级脆弱性风险
   */
  private List<PolicyFragility> lowLevelPolicyFragilityList;

  /**
   * 中等级脆弱性风险
   */
  private List<PolicyFragility> middleLevelPolicyFragilityList;

  /**
   * 高等级脆弱性风险
   */
  private List<PolicyFragility> highLevelPolicyFragilityList;

}
