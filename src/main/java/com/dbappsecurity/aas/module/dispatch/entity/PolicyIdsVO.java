package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import com.dbappsecurity.aas.module.dispatch.service.PolicyIgnoreRuleConfigHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 脆弱性策略视图类-ids
 *
 * @author lxq
 * @ClassName PolicyIdsVO.java
 * @createTime 2023/06/06 16:02:00
 */
@Data
@Accessors(chain = true)
public class PolicyIdsVO implements Serializable {

  /**
   * 脆弱性策略主键ID-ids
   */
  private String policyIdsId;

  /**
   * 脆弱性策略名称-ids
   */
  private String policyIdsName;

  /**
   * 脆弱性策略处置建议-ids
   */
  private String policyIdsHandleProposal;


  /**
   * 脆弱性策略可被利用方式-ids
   */
  private String policyIdsUsableWay;

  /**
   * 脆弱性策略状态 disable 禁用，enable 启用
   */
  private StatusEnum policyIdsStatus;

  /**
   * 脆弱性策略严重等级 1-低 2-中 3-高
   */
  private Integer policyIdsLevel;

  /**
   * 脆弱性策略来源 system 系统内置，user 用户创建
   */
  private SourceEnum policyIdsSource;

  /**
   * 脆弱性策略检测规则配置详情配置(保存在数据库中的json格式) {@link PolicyCheckRuleConfigHandler.PolicyRuleExpressionConfig}
   */
  @JsonIgnore
  private String policyIdsCheckRule;

  /**
   * 脆弱性策略检测规则配置详情集合
   */
  private List<RuleInfo> policyIdsCheckRuleList;

  /**
   * 脆弱性策略检测规则配置详情表达式
   */
  private String policyIdsCheckRuleExpression;

  /**
   * 脆弱性策略例外规则配置详情
   */
  @JsonSerialize(converter = PolicyIgnoreRuleConfigHandler.class)
  private String policyIdsIgnoreRule;

  /**
   * 脆弱性策略 ids规则标签ID
   */
  private Integer idsTagId;

  /**
   * 脆弱性策略 ids详细规则数量
   */
  private Integer idsRuleCount;


  private List<String> idsIgnoreRuleList;

}
