package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import com.dbappsecurity.aas.module.dispatch.service.PolicyIgnoreRuleConfigHandler;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为策略视图类
 *
 * @author stream.shen
 * @ClassName PolicyBehaviorVO.java
 * @createTime 2022/12/30 16:18:00
 */
@Data
@Accessors(chain = true)
public class PolicyBehaviorVO implements Serializable {

  /**
   * 行为风险策略主键ID
   */
  private String policyBehaviorId;

  /**
   * 行为风险策略名称
   */
  private String policyBehaviorName;

  /**
   * 行为风险策略状态：disable未启用，enable启用
   */
  private StatusEnum policyBehaviorStatus;

  /**
   * 行为风险策略来源：system系统内置，user用户添加
   */
  private SourceEnum policyBehaviorSource;

  /**
   * 行为风险策略描述
   */
  private String policyBehaviorDesc;

  /**
   * 行为风险策略等级：1低风险，2中风险，3高风险
   */
  private Integer policyBehaviorLevel;

  /**
   * 行为风险策略主体
   */
  @JsonRawValue
  private String policyBehaviorBody;

  /**
   * 行为风险指定API
   */
  @JsonRawValue
  private String policyBehaviorApi;

  /**
   * 行为风险策略检测规则配置(保存在数据库中的json格式) {@link PolicyCheckRuleConfigHandler.PolicyRuleExpressionConfig}
   */
  @JsonIgnore
  private String policyBehaviorCheckRule;

  /**
   * 行为性策略检测规则配置详情集合
   */
  private List<RuleInfo> policyBehaviorCheckRuleList;

  /**
   * 行为性策略检测规则配置详情表达式
   */
  private String policyBehaviorCheckRuleExpression;

  /**
   * 行为风险策略例外规则配置
   */
  @JsonSerialize(converter = PolicyIgnoreRuleConfigHandler.class)
  private String policyBehaviorIgnoreRule;

  /**
   * 行为风险指定协议
   */
  @JsonRawValue
  private String policyBehaviorProtocol;

  /**
   * 行为风险指定日志类型
   */
  @JsonRawValue
  private String policyBehaviorLogType;

}
