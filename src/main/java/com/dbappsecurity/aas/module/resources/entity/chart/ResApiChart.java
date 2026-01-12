package com.dbappsecurity.aas.module.resources.entity.chart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API
 * 资源可视化模块视图类
 *
 * @author stream.shen
 * @ClassName ResApiChart.java
 * @createTime 2022/11/24 9:55:00
 */
@Data
@Accessors(chain = true)
@JsonInclude(Include.NON_NULL)
public class ResApiChart {
  /**
   * 数量
   */
  private Long count;

  /**
   * api部署域名称
   */
  private String apiDestDomainName;

  /**
   * api部署域主键ID
   */
  private String apiDestDomainId;

}
