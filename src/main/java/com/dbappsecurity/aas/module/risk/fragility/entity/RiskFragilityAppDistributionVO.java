package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.util.StdConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性风险应用分布展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityAppDistributionVO.java
 * @createTime 2022/12/13 19:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityAppDistributionVO implements Serializable {

  private static final long serialVersionUID = 7802935857886419160L;

  /**
   * 脆弱性风险应用资源ID
   */
  private String riskFragilityAppId;

  /**
   * 脆弱性风险应用资源名称
   */
  private String riskFragilityAppName;

  /**
   * 脆弱性风险应用资源状态
   */
  @JsonSerialize(converter = ResAppStatusConverter.class)
  private ResStatusEnum riskFragilityAppStatus;

  /**
   * 脆弱性风险应用资源数量
   */
  private Long riskFragilityAppNum;

  public static class ResAppStatusConverter extends StdConverter<ResStatusEnum, String> {

    @Override
    public String convert(ResStatusEnum resStatusEnum) {
      return resStatusEnum.getDesc();
    }
  }

}
