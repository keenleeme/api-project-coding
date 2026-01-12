package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 脆弱性风险列表查询类
 *
 * @author zhen.li
 * @ClassName RiskFragilityQuery.java
 * @createTime 2022/12/8 14:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class RiskFragilityQuery extends SubstepQuery implements Serializable {

  private static final long serialVersionUID = 3383300334564359236L;

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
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
   * API资源ID(英文逗号隔开)
   */
  @CommaList
  private String apiId;

  /**
   * 应用ID(英文逗号隔开)
   */
  @CommaList
  private String appId;

  /**
   * 应用状态(英文逗号隔开)
   */
  @CommaList
  private String appStatus;

  /**
   * API路径(英文逗号隔开，前后模糊查询)
   */
  @LikeEscape
  private String apiPath;

  /**
   * API请求数据标签 多个用逗号拼接
   */
  @CommaList
  private String reqDataTagName;

  /**
   * API返回数据标签 多个用逗号拼接
   */
  @CommaList
  private String rspDataTagName;
  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagNameAnd;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @CommaList
  private String rspDataTagNameAnd;
  /**
   * 脆弱性风险当前处理状态 unhandled 未处理，excluded 已排除，confirmed 已确认，issued 已下发，verifiable 可验证，repaired 已修复
   */
  @CommaList
  private String riskFragilityCurrHandleStatus;

  /**
   * API访问域 多个用逗号拼接
   */
  @CommaList
  private String apiSrcDomain;

  /**
   * API部署域 多个用逗号拼接
   */
  @CommaList
  private String apiDestDomain;

  /**
   * 脆弱性风险ID 多个用逗号拼接
   */
  @CommaList
  private String riskFragilityId;

  /**
   * 脆弱性策略ID 多个用逗号拼接
   */
  @CommaList
  private String policyFragilityId;

  /**
   * 脆弱性策略名称 多个用逗号拼接
   */
  @CommaList
  private String policyFragilityName;

  /**
   * 脆弱性策略严重等级 多个用逗号拼接
   */
  @CommaList
  private String policyFragilityLevel;

  /**
   * 脆弱性风险返回状态 多个用逗号拼接
   */
  @CommaList
  private String rspSuccess;

  /**
   * 是否开启不查询已排除 0 不开启 1 开启
   */
  private YesNoEnum noQueryExcluded;

  /**
   *AI解读是否为攻击行为 0 未知 1 正常 2 恶意
   */
  @CommaList
  private String aiInterpretationIsMalicious;

  /**
   * AI解读是否攻击成功 0 是 1 否 2 未知
   */
  @CommaList
  private String aiInterpretationIsSuccess;

  /**
   * 策略类型
   * @see PolicyFragilieyRiskTypeEnum
   */
  private String policyFragilityRiskType;

  /**
   * 分页查询数据
   */
  @Valid
  @JsonUnwrapped
  private Pages<RiskFragilityVO> pages;

}
