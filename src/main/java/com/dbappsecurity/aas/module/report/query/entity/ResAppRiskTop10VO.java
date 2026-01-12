package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ResStatusEnumDescConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;

/**
 * 资产风险情况风险-脆弱性应用TOP10(APP)视图类
 *
 * @author stream.shen
 * @ClassName ResAppRiskTop10VO.java
 * @createTime 2023/3/16 17:19:00
 */
@Data
public class ResAppRiskTop10VO {

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 风险API数量
   */
  private Long resApiRiskNum;

  /**
   * 低风险API数量
   */
  private Long resApiLowRiskNum;

  /**
   * 中风险API数量
   */
  private Long resApiMiddleRiskNum;

  /**
   * 高风险API数量
   */
  private Long resApiHighRiskNum;

  /**
   * 应用状态名称
   */
  @JsonSerialize(converter = ResStatusEnumDescConverter.class)
  private ResStatusEnum appStatusName;

  /**
   * 应用状态
   */
  private ResStatusEnum appStatus;

}
