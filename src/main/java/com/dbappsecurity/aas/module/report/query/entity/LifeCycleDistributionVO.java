package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import lombok.Data;

import java.util.List;

/**
 * 生命周期分布报表视图类
 *
 * @author zhen.li
 * @ClassName LifeCycleDistributionVO.java
 * @createTime 2022/11/21 19:28:00
 */
@Data
public class LifeCycleDistributionVO {

  /**
   * 应用生命周期分布
   */
  private List<ReportChart> appLifeCycleDistribution;

  /**
   * API生命周期分布
   */
  private List<ReportChart> apiLifeCycleDistribution;

}
