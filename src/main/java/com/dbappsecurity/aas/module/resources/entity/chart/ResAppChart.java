package com.dbappsecurity.aas.module.resources.entity.chart;

import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ResLifeCycleEnumDescConverter;
import com.dbappsecurity.aas.module.resources.entity.json.ResStatusEnumDescConverter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源可视化模块视图类
 *
 * @author stream.shen
 * @ClassName ResAppChart.java
 * @createTime 2022/11/24 9:35:00
 */
@Data
@Accessors(chain = true)
@JsonInclude(Include.NON_NULL)
public class ResAppChart {

  /**
   * 数量
   */
  private Long count;

  /**
   * 应用部署域名称
   */
  private String appDestDomainName;

  /**
   * 应用部域主键ID
   */
  private String appDestDomainId;

  /**
   * 应用访问域名称
   */
  private String appSrcDomainName;

  /**
   * 应用访问域主键ID
   */
  private String appSrcDomainId;

  /**
   * 应用状态
   */
  @JsonSerialize(converter = ResStatusEnumDescConverter.class)
  private ResStatusEnum appStatus;


  /**
   * 应用生命周期
   */
  @JsonSerialize(converter = ResLifeCycleEnumDescConverter.class)
  private ResLifeCycleEnum appLifeCycle;

  /**
   * 应用协议
   */
  private String protoApp;

}
