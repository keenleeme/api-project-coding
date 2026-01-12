package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.BehaviorQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.json.AppIds2QueryConditionV2Converter;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为分风险详情 风险性分析查询条件对象
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAnalyzeBO.java
 * @createTime 2022/12/27 17:17:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAnalyzeQuery extends UserAuthAssetQuery {

  /**
   * 访问UA(精确查询)
   */
  private String userAgent;

  /**
   * sip(单IP模糊查询)
   */
  private String sip;

  /**
   * sip(单IP精准查询)
   */
  private String sipEq;

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用主键DI查询条件
   */
  private List<AppIdQueryCondition> appIdQueryConditionList;

  /**
   * 应用名称(单应用名称模糊查询)
   */
  private String appName;

  /**
   * 应用状态
   */
  @CommaList
  private String appStatus;

  /**
   * 账号(单IP模糊查询)
   */
  private String loginUser;

  /**
   * 账号(单IP精准查询)
   */
  private String loginUserEq;

  /**
   * 行为风险主键ID
   */
  @NotBlank(message = "行为风险主键ID不能为null或空")
  private String riskBehaviorId;

  /**
   * top数量限制
   */
  private Integer topLimitNum;

  /**
   * 起始时间(Unix时间戳)
   */
  private Long startTime;

  /**
   * 结束时间(Unix时间戳)
   */
  private Long endTime;

  /**
   * 行为风险主体信息类别
   */
  @JsonIgnore
  private RiskBehaviorBodyClassEnum riskBehaviorBodyClass;

  /**
   * 行为风险主体信息对象
   */
  @JsonIgnore
  private RiskBehaviorBodyInfoConfig riskBehaviorBodyInfoConfig;

  /**
   * 行为风险策略主键ID
   */
  @JsonIgnore
  private String policyBehaviorId;

  /**
   * 网段查询条件
   */
  @IpDictId2Query
  @JsonProperty("ipDictId")
  private IpDictQuery ipDictQuery ;

  /**
   * dip和port拼接,格式为"dip_port",多个用逗号拼接
   */
  private String dipPort;

  /**
   * 行为风险查询条件类
   */
  private BehaviorQueryCondition behaviorQueryCondition;

  public void setAppId(String appId){
    this.appId = appId;
    this.appIdQueryConditionList = AppIds2QueryConditionV2Converter.getInstance().convert(appId);
  }

  public void setStartTime(Long startTime) {
    if (startTime != null) {
      this.startTime = startTime * 1000L;
    }
  }

  public void setEndTime(Long endTime) {
    if (endTime != null) {
      this.endTime = endTime * 1000L;
    }
  }

}
