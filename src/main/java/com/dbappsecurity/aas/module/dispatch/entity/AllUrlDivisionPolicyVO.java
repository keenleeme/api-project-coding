package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * URL划分策略下发视图类
 *
 * @author zhen.li
 * @ClassName AllUrlDivisionPolicyVO.java
 * @createTime 2022/12/20 17:01:00
*/
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllUrlDivisionPolicyVO implements Serializable {

  /**
   * URL划分策略主键ID
   */
  private String policyUrlDivisionId;


  /**
   * URL划分策略名称
   */
  private String policyUrlDivisionName;


  /**
   * URL划分策略规则组配置详情
   * { "ruleId":"11", "ruleClass": "ruleApiDivisionURL",//URL "ruleConfig":"{\"regexExpression\":\"\"}" }
   */
  private List<RuleInfo> policyUrlDivisionRuleConfigList;

  /**
   * URL划分策略规则组关系表达式
   * <br>
   * 0|1|2|3###0=11&1=22&2=33&3=44
   */
  private String policyUrlDivisionRuleExpression;

  /**
   * URL划分策略备注
   */
  private String policyUrlDivisionComment;

  /**
   * URL划分策略状态：enable启用 disable禁用
   */
  private StatusEnum policyUrlDivisionStatus;

  /**
   * URL划分策略来源：system系统内置，user用户创建
   */
  private SourceEnum policyUrlDivisionSource;

}
