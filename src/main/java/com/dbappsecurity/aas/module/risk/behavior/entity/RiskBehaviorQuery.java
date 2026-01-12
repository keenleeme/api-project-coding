package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorBodyAccountIdHandler;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityAiInterpretationMaliciousEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/12/22 13:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorQuery extends SubstepQuery implements Serializable {

  private static final long serialVersionUID = -5012005053855419888L;

  /**
   * 行为风险策略主键ID(英文逗号间隔)
   */
  @CommaList
  private String policyBehaviorId;

  /**
   * 行为风险策略名称(英文逗号间隔)
   */
  @CommaList
  private String policyBehaviorName;

  /**
   * 行为风险主键ID(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorId;

  /**
   * 行为风险主体信息IP
   */
  @CommaList
  private String riskBehaviorBodyIp;

  /**
   * 行为风险IP筛选表达式
   */
  private String riskBehaviorIpExp;

  /**
   * 行为风险主体信息账号
   */
  @JsonProperty("riskBehaviorBodyAccountId")
  @JsonDeserialize(converter = RiskBehaviorBodyAccountIdHandler.class)
  private List<RiskBehaviorAccountIdQueryCondition> riskBehaviorBodyAccountQueryConditionList;

  /**
   * 行为风险主体账号名称
   */
  @CommaList
  private String accountName;

  /**
   * 查询范围开始时间戳（Unix毫秒）
   */
  private LocalDateTime discoverStartTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   */
  private LocalDateTime discoverEndTime;

  /**
   * 最后活跃时间开始时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 最后活跃时间结束时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * 行为风险请求数据标签(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorReqDataTagName;

  /**
   * 行为风险返回数据标签(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorRspDataTagName;
  /**
   * 行为风险请求数据标签(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorReqDataTagNameAnd;

  /**
   * 行为风险返回数据标签(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorRspDataTagNameAnd;
  /**
   * 行为风险处置状态：unhandled未处理，excluded已排除，confirmed已确认(英文逗号间隔)
   */
  @CommaList
  private String riskBehaviorHandleStatus;

  /**
   * 行为风险策略严重等级(英文逗号间隔)
   */
  @CommaList
  private String policyBehaviorLevel;

  /**
   * 行为风险策略类型 aas, dataEye
   */
  private DataEyeRuleTypeEnum policyBehaviorType;


  /**
   * 是否开启不查询已排除 0 不开启 1 开启
   */
  private YesNoEnum noQueryExcluded;

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用状态
   */
  @CommaList
  private String appStatus;

  /**
   * AI解读研判结论 0 待人工研判 1 误报 2 真实
   */
  private RiskFragilityAiInterpretationMaliciousEnum aiInterpretationAnalysisConclusion;

  /**
   * 访问UA
   */
  private String userAgent;

  /**
   * 来源IP集合(英文逗号隔开)
   */
  private String sip;

  /**
   * 来源IP(精确查询)
   */
  private String sipEq;

  /**
   * 登陆账号
   */
  private String loginUser;

  /**
   * 登陆账号(精确查询)
   */
  private String loginUserEq;

  /**
   * 策略类型
   * @see com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   */
  private String policyBehaviorRiskType;

  /**
   * API路径
   */
  private String apiPath;


  /**
   * 网段查询条件
   */
  @IpDictId2Query
  @JsonProperty("ipDictId")
  private IpDictQuery ipDictQuery ;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
