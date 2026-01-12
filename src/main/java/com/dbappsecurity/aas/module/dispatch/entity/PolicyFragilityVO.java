package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import com.dbappsecurity.aas.module.dispatch.service.PolicyIgnoreRuleConfigHandler;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 脆弱性策略视图类
 *
 * @author stream.shen
 * @ClassName PolicyFragilityVO.java
 * @createTime 2022/12/30 16:02:00
 */
@Data
@Accessors(chain = true)
public class PolicyFragilityVO implements Serializable {

  /**
   * 脆弱性策略主键ID
   */
  private String policyFragilityId;

  /**
   * 脆弱性策略名称
   */
  private String policyFragilityName;

  /**
   * 脆弱性策略处置建议
   */
  private String policyFragilityHandleProposal;


  /**
   * 脆弱性策略可被利用方式
   */
  private String policyFragilityUsableWay;

  /**
   * 脆弱性策略状态 disable 禁用，enable 启用
   */
  private StatusEnum policyFragilityStatus;

  /**
   * 脆弱性策略严重等级 1-低 2-中 3-高
   */
  private Integer policyFragilityLevel;

  /**
   * 脆弱性策略来源 system 系统内置，user 用户创建
   */
  private SourceEnum policyFragilitySource;

  /**
   * 脆弱性策略检测规则配置详情配置(保存在数据库中的json格式) {@link PolicyCheckRuleConfigHandler.PolicyRuleExpressionConfig}
   */
  @JsonIgnore
  private String policyFragilityCheckRule;

  /**
   * 脆弱性策略检测规则配置详情集合
   */
  private List<RuleInfo> policyFragilityCheckRuleList;

  /**
   * 脆弱性策略检测规则配置详情表达式
   */
  private String policyFragilityCheckRuleExpression;

  /**
   * 脆弱性策略例外规则配置详情
   */
  @JsonSerialize(converter = PolicyIgnoreRuleConfigHandler.class)
  private String policyFragilityIgnoreRule;

  /**
   * 脆弱性策略默认告警结果
   */
  private String defaultAlarmResult;
}
