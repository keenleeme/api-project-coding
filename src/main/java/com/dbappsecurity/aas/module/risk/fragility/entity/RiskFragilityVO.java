package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 脆弱性风险列表展示VO类
 *
 * @author zhen.li
 * @ClassName RiskFragilityVO.java
 * @createTime 2022/12/8 14:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityVO extends RiskFragility {

  private static final long serialVersionUID = -6405201028318855350L;

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * API接口路径
   */
  private String apiPath;

  /**
   * app域名
   */
  private String appName;

  /**
   * 应用状态 不重要/unimportant、确认/confirmed、关键/pivotal、/未标识/unidentified
   */
  @ExcelProperty(converter = ResStatusConverter.class)
  private ResStatusEnum appStatus;

  /**
   * 应用域名
   */
  private String appDomain;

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
   * 访问量
   */
  @OrderByField(name = "apiVisitNum", orderSql = "apiVisitNum")
  private Long apiVisitNum;

  /**
   * 去重数据量
   */
  @OrderByField(name = "apiNoRepeatDataVolume", orderSql = "apiNoRepeatDataVolume")
  private Long apiNoRepeatDataVolume;

  /**
   * 访问域
   */
  private String apiSrcDomain;

  /**
   * 访问域主键ID
   */
  private String apiSrcDomainId;

  /**
   * 部署域
   */
  private String apiDestDomain;

  /**
   * 部署域主键ID
   */
  private String apiDestDomainId;

  /**
   * API请求数据标签
   */
  private String reqDataTagName;

  /**
   * API返回数据标签
   */
  private String rspDataTagName;

  /**
   * 告警信息
   */
  private String alarmInfo;

  /**
   * 来源IP(访问者IP)
   */
  private String sip;

  /**
   * 应用IP
   */
  private String dip;

  /**
   * 来源端口
   */
  private Integer sport;

  /**
   * 应用端口
   */
  private Integer dport;

  /**
   * 策略类型
   * @see PolicyFragilieyRiskTypeEnum
   */
  private String policyFragilityRiskType;

  /**
   * 策略类型名称
   * @see PolicyFragilieyRiskTypeEnum
   */
  private String policyFragilityRiskTypeName;

  /**
   * 响应码
   */
  private String rspCode;

  /**
   * 响应内容是否成功 默认1，成功1，失败0 尝试2
   */
  private Integer rspSuccess;

  /**
   * 响应内容是否成功 成功，失败，尝试
   */
  private String rspSuccessStr;

  public void setRspSuccessStr(Integer rspSuccess) {
    this.rspSuccessStr = (rspSuccess == 1 ? "成功" : (rspSuccess == 0 ? "失败" : "尝试"));
  }
}
