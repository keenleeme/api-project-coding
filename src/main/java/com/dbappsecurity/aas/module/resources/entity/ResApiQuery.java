package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;

import java.time.LocalDateTime;

import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import jakarta.validation.Valid;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 * API资源分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2022/06/29 21:04:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResApiQuery extends SubstepQuery {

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
   * API接口路径(前后模糊)
   */
  @LikeEscape
  private String apiPath;

  /**
   * API请求方法(全部大写)
   */
  private String apiMethod;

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
   * API类型(英文逗号隔开)
   */
  @CommaList
  private String apiType;

  /**
   * API名称(前后模糊)
   */
  @LikeEscape
  private String apiName;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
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
   * 生命周期(英文逗号隔开)
   */
  @CommaList
  private String apiLifeCycle;

  /**
   * 返回类型(英文逗号隔开)
   */
  @CommaList
  private String apiContentType;

  /**
   * 部署域(英文逗号隔开)
   */
  @CommaList
  private String apiDestDomain;

  /**
   * 访问域(英文逗号隔开)
   */
  @CommaList
  private String apiSrcDomain;

  /**
   * 敏感数据标签(英文逗号隔开)
   */
  @CommaList
  private String sensitiveDataTag;

  /**
   * API 分类
   */
  private ApiClassEnum apiClass;

  /**
   * 用于区分是否查询URL资源
   */
  private Integer enableUrlSelect;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  private Integer isScanningAssets;

  /**
   * 最后活跃时间开始时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 最后活跃时间结束时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * 脆弱性风险等级(英文逗号间隔)
   */
  @CommaList
  private String policyFragilityLevel;

  /**
   * 脆弱性风险策略主键ID(英文逗号间隔)
   */
  @CommaList
  private String policyFragilityId;

  /**
   * 脆弱性风险策略名称(英文逗号间隔)
   */
  @CommaList
  private String policyFragilityName;

  /**
   * AI解读是否为API(0-否 1-是)(或)
   */
  private Integer aiInterpretationIsApi;

  /**
   * AI解读业务类型
   */
  @CommaList
  private String aiInterpretationBusinessTypeOr;

  /**
   * AI解读业务数据(或)
   */
  @CommaList
  private String aiInterpretationBusinessDataOr;

  /**
   * AI解读业务数据(且)
   */
  @CommaList
  private String aiInterpretationBusinessDataAnd;

  @Valid
  @JsonUnwrapped
  private Pages pages;
  /**
   * api访问量大于等于
   */
  private String apiVisitNumGe;

  /**
   * api访问量小于等于
   */
  private String apiVisitNumLe;
}
